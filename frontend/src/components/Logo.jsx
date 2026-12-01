/** Marca do sistema: um ticket estilizado. */
export default function Logo({ tamanho = 28 }) {
  return (
    <svg width={tamanho} height={tamanho} viewBox="0 0 32 32" aria-hidden="true" className="logo">
      <path
        d="M4 9a3 3 0 0 1 3-3h18a3 3 0 0 1 3 3v3a4 4 0 0 0 0 8v3a3 3 0 0 1-3 3H7a3 3 0 0 1-3-3v-3a4 4 0 0 0 0-8z"
        fill="currentColor"
      />
      <path d="M12 6v20" stroke="var(--fundo)" strokeWidth="1.6" strokeDasharray="2 2" />
      <path d="M16 16.2l2 2 4.5-4.5" stroke="var(--fundo)" strokeWidth="2.2" fill="none" strokeLinecap="round" strokeLinejoin="round" />
    </svg>
  )
}
