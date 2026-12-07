/** Glifo de la marca: un cubo con núcleo ámbar. El texto que lo acompaña ya da el nombre. */
export function Glifo() {
  return (
    <svg className="marca__glifo" viewBox="0 0 32 32" aria-hidden="true" focusable="false">
      <path
        d="M16 2.5 28 9.25v13.5L16 29.5 4 22.75V9.25z"
        fill="#00e5ff"
        fillOpacity=".1"
        stroke="#00e5ff"
        strokeWidth="1.5"
        strokeLinejoin="round"
      />
      <path
        d="M4 9.25 16 16l12-6.75M16 16v13.5"
        fill="none"
        stroke="#00e5ff"
        strokeWidth="1.2"
        strokeLinejoin="round"
        opacity=".55"
      />
      <circle cx="16" cy="16" r="2.4" fill="#ffb000" />
    </svg>
  )
}

/** Marca completa: glifo y nombre. Se usa como título en el acceso y como enlace en la cabecera. */
export default function Marca({ className }: { className?: string }) {
  return (
    <span className={className ? `marca ${className}` : 'marca'}>
      <Glifo />
      <span>
        Redes <b>Blockchain</b>
      </span>
    </span>
  )
}
