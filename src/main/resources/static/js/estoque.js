document.querySelectorAll('.quantidade').forEach((bloco) => {
    const exibicao = bloco.querySelector('.quantidade-exibicao');
    const edicao = bloco.querySelector('.quantidade-edicao');
    const campo = edicao.querySelector('input[name="quantidade"]');

    const abrirEdicao = () => {
        exibicao.hidden = true;
        edicao.hidden = false;
        campo.focus();
        campo.select();
    };

    const fecharEdicao = () => {
        edicao.hidden = true;
        exibicao.hidden = false;
    };

    bloco.querySelector('[data-editar]').addEventListener('click', abrirEdicao);
    bloco.querySelector('[data-cancelar]').addEventListener('click', fecharEdicao);
    campo.addEventListener('keydown', (evento) => {
        if (evento.key === 'Escape') {
            fecharEdicao();
        }
    });
});
