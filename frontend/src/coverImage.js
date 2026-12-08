export function coverImageSrc(base64) {
  return base64 ? `data:image/png;base64,${base64}` : '';
}
