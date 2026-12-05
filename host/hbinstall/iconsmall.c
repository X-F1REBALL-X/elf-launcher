/* Shrink catalog icons once so the console browser does not decode
 * 1024px images for a 54px tile. */
#pragma clang diagnostic push
#pragma clang diagnostic ignored "-Weverything"
#define STBI_NO_STDIO
#define STBI_ONLY_PNG
#define STBI_ONLY_JPEG
#define STBI_NO_LINEAR
#define STBI_NO_HDR
#define STB_IMAGE_IMPLEMENTATION
#include "third_party/stb_image.h"
#define STBI_WRITE_NO_STDIO
#define STB_IMAGE_WRITE_IMPLEMENTATION
#include "third_party/stb_image_write.h"
#pragma clang diagnostic pop

#include <stdint.h>
#include <stdlib.h>
#include <string.h>

#include "iconsmall.h"

typedef struct {
  uint8_t *p;
  size_t n, cap;
} wbuf;

static void wb_put(void *ctx, void *data, int size) {
  wbuf *w = ctx;
  if (!w->p || size <= 0)
    return;
  if (w->n + (size_t)size > w->cap) {
    size_t nc = (w->n + (size_t)size) * 2;
    uint8_t *np = realloc(w->p, nc);
    if (!np) {
      free(w->p);
      w->p = 0;
      return;
    }
    w->p = np;
    w->cap = nc;
  }
  memcpy(w->p + w->n, data, (size_t)size);
  w->n += (size_t)size;
}

/* 0 = smaller PNG in *out, 1 = already small or cannot shrink */
int icon_shrink(const uint8_t *in, size_t n, int max, uint8_t **out, size_t *outn) {
  int w, h, ch, dw, dh, x, y;
  uint8_t *src, *dst;
  wbuf wb;
  *out = 0;
  *outn = 0;
  if (!in || n < 8 || n > 4 * 1024 * 1024 || max < 16)
    return 1;
  src = stbi_load_from_memory(in, (int)n, &w, &h, &ch, 4);
  if (!src)
    return 1;
  if (w <= max && h <= max) {
    stbi_image_free(src);
    return 1;
  }
  if (w >= h) {
    dw = max;
    dh = (int)((long long)h * max / w);
  } else {
    dh = max;
    dw = (int)((long long)w * max / h);
  }
  if (dw < 1)
    dw = 1;
  if (dh < 1)
    dh = 1;
  dst = malloc((size_t)dw * dh * 4);
  if (!dst) {
    stbi_image_free(src);
    return 1;
  }
  /* box filter, alpha weighted so edges do not go dark */
  for (y = 0; y < dh; y++) {
    int y0 = (int)((long long)y * h / dh), y1 = (int)((long long)(y + 1) * h / dh);
    if (y1 <= y0)
      y1 = y0 + 1;
    for (x = 0; x < dw; x++) {
      int x0 = (int)((long long)x * w / dw), x1 = (int)((long long)(x + 1) * w / dw);
      unsigned long long r = 0, g = 0, b = 0, a = 0, cnt = 0;
      int yy, xx;
      uint8_t *d = dst + ((size_t)y * dw + x) * 4;
      if (x1 <= x0)
        x1 = x0 + 1;
      for (yy = y0; yy < y1; yy++) {
        const uint8_t *s = src + ((size_t)yy * w + x0) * 4;
        for (xx = x0; xx < x1; xx++, s += 4) {
          r += (unsigned)s[0] * s[3];
          g += (unsigned)s[1] * s[3];
          b += (unsigned)s[2] * s[3];
          a += s[3];
          cnt++;
        }
      }
      if (a) {
        d[0] = (uint8_t)(r / a);
        d[1] = (uint8_t)(g / a);
        d[2] = (uint8_t)(b / a);
      } else {
        d[0] = d[1] = d[2] = 0;
      }
      d[3] = (uint8_t)(a / cnt);
    }
  }
  stbi_image_free(src);
  wb.cap = (size_t)dw * dh * 2 + 1024;
  wb.n = 0;
  wb.p = malloc(wb.cap);
  if (!wb.p || !stbi_write_png_to_func(wb_put, &wb, dw, dh, 4, dst, dw * 4) || !wb.p || !wb.n) {
    free(wb.p);
    free(dst);
    return 1;
  }
  free(dst);
  *out = wb.p;
  *outn = wb.n;
  return 0;
}