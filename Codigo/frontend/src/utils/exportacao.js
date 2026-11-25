// RF44 (T8): exportação das listas em CSV e impressão em PDF.

// Mesmo formato da exportação de Usuários: campos entre aspas, separador
// ponto e vírgula e BOM no início para o Excel reconhecer os acentos.
export function baixarCsv(nomeArquivo, cabecalho, linhas) {
    const conteudo = [cabecalho, ...linhas]
        .map((linha) => linha
            .map((valor) => `"${String(valor ?? '').replace(/"/g, '""')}"`)
            .join(';'))
        .join('\n');

    const arquivo = new Blob([String.fromCharCode(0xfeff) + conteudo], {
        type: 'text/csv;charset=utf-8',
    });

    const link = document.createElement('a');
    link.href = URL.createObjectURL(arquivo);
    link.download = nomeArquivo;
    link.click();

    // Revogar na hora cancela o download em alguns navegadores (Firefox).
    setTimeout(() => URL.revokeObjectURL(link.href), 1000);
}

// Abre a impressão do navegador, que permite salvar em PDF. O menu, o
// cabeçalho e os botões ficam de fora (styles/impressao.css).
export function imprimirTela() {
    window.print();
}
