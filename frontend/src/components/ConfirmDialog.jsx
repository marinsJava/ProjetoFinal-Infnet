import { useEffect, useRef } from 'react'

export default function ConfirmDialog({ titulo, mensagem, confirmarRotulo = 'Excluir', processando, onConfirm, onCancel }) {
    const ref = useRef(null)

    useEffect(() => {
        const dialogo = ref.current
        if (dialogo && !dialogo.open) dialogo.showModal()
        return () => { if (dialogo?.open) dialogo.close() }
    }, [])

    return (
        <dialog
            ref={ref}
            className="dialog"
            onCancel={(e) => { e.preventDefault(); if (!processando) onCancel() }}
        >
            <h2>{titulo}</h2>
            <p>{mensagem}</p>
            <div className="actions">
                <button className="ghost" onClick={onCancel} disabled={processando}>Cancelar</button>
                <button className="danger" onClick={onConfirm} disabled={processando}>
                    {processando ? 'Excluindo…' : confirmarRotulo}
                </button>
            </div>
        </dialog>
    )
}
