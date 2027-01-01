#include "ggml.h"
#include <arm_neon.h>
#include <cstring>

// The pinned ggml CPU dispatcher references this C symbol from ggml-cpu.c.
// Only the arm64 Libra link wraps it. No optional BF16 ISA is required.
extern "C" void __real_ggml_vec_dot_bf16(int, float *, size_t, ggml_bf16_t *, size_t,
                                         ggml_bf16_t *, size_t, int);

static inline uint16x8_t load_block(const ggml_bf16_t *src) {
    static_assert(sizeof(ggml_bf16_t) == sizeof(uint16_t));
    uint16x8_t block;
    std::memcpy(&block, src, sizeof(block));
    return block;
}

static inline float32x4_t expand(uint16x4_t values) {
    return vreinterpretq_f32_u32(vshll_n_u16(values, 16));
}

extern "C" void __wrap_ggml_vec_dot_bf16(int n, float *result, size_t bs,
                                         ggml_bf16_t *x, size_t bx,
                                         ggml_bf16_t *y, size_t by, int rows) {
    if (rows != 1 || n < 8) {
        __real_ggml_vec_dot_bf16(n, result, bs, x, bx, y, by, rows);
        return;
    }
    // Match the scalar CPU path's float products and double accumulation.
    // Independent lanes change the reduction order, not the stored weights.
    float64x2_t a = vdupq_n_f64(0), b = a, c = a, d = a;
    int i = 0;
    for (; i <= n - 8; i += 8) {
        const auto left = load_block(x + i);
        const auto right = load_block(y + i);
        const auto lo = vmulq_f32(expand(vget_low_u16(left)), expand(vget_low_u16(right)));
        const auto hi = vmulq_f32(expand(vget_high_u16(left)), expand(vget_high_u16(right)));
        a = vaddq_f64(a, vcvt_f64_f32(vget_low_f32(lo)));
        b = vaddq_f64(b, vcvt_high_f64_f32(lo));
        c = vaddq_f64(c, vcvt_f64_f32(vget_low_f32(hi)));
        d = vaddq_f64(d, vcvt_high_f64_f32(hi));
    }
    double sum = vaddvq_f64(vaddq_f64(vaddq_f64(a, b), vaddq_f64(c, d)));
    for (; i < n; ++i) {
        float left, right;
        const uint32_t xl = uint32_t(x[i].bits) << 16;
        const uint32_t yl = uint32_t(y[i].bits) << 16;
        std::memcpy(&left, &xl, sizeof(left));
        std::memcpy(&right, &yl, sizeof(right));
        sum += left * right;
    }
    *result = static_cast<float>(sum);
}
