export function ehRegistroDesatualizado(falha) {
  return falha?.status === 404 || falha?.status === 409
}
