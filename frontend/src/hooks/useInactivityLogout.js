import { useEffect, useRef } from 'react'

const EVENTOS = ['mousedown', 'keydown', 'touchstart', 'scroll']

export function useInactivityLogout(ativo, limiteMs, aoInativar) {
    const callback = useRef(aoInativar)
    useEffect(() => { callback.current = aoInativar })

    useEffect(() => {
        if (!ativo) return undefined
        let timer
        const reiniciar = () => {
            clearTimeout(timer)
            timer = setTimeout(() => callback.current(), limiteMs)
        }
        EVENTOS.forEach((evento) => window.addEventListener(evento, reiniciar, { passive: true }))
        reiniciar()
        return () => {
            clearTimeout(timer)
            EVENTOS.forEach((evento) => window.removeEventListener(evento, reiniciar))
        }
    }, [ativo, limiteMs])
}
