document.addEventListener('DOMContentLoaded', () => {
    carregarFavoritos();
});

function getFavoritos() {
    return JSON.parse(localStorage.getItem('favoritos')) || [];
}

function saveFavoritos(favoritos) {
    localStorage.setItem('favoritos', JSON.stringify(favoritos));
}

async function carregarFavoritos() {
    const gridContainer = document.querySelector('.favorites-grid');
    if (!gridContainer) {
        console.error("Container .favorites-grid não foi encontrado!");
        return;
    }

    const idsFavoritos = getFavoritos();
    gridContainer.innerHTML = '';

    if (idsFavoritos.length === 0) {
        gridContainer.innerHTML = '<p class="empty-fav-message">Você ainda não adicionou jogos aos favoritos.</p>';
        return;
    }

    for (const id of idsFavoritos) {
        try {
            const response = await fetch(`http://localhost:8080/api/jogo/${id}`);
            if (!response.ok) throw new Error(`Falha ao buscar jogo ID ${id}`);
            const jogo = await response.json();
            const cardElement = criarCardFavorito(jogo);
            gridContainer.appendChild(cardElement);
        } catch (error) {
            console.error(`Erro ao carregar jogo ID ${id}:`, error);
            gridContainer.appendChild(criarCardDeErro(id));
        }
    }
}

function criarCardFavorito(jogo) {
    const card = document.createElement('div');
    card.className = 'favorite-card';
    card.setAttribute('data-game-id', jogo.id);

    const infoJogo = (jogo.generos && jogo.generos.length > 0)
                       ? jogo.generos[0].name 
                       : `⭐ ${jogo.avaliacao ? jogo.avaliacao.toFixed(2) : 'N/A'}`;

    card.innerHTML = `
        <img src="${jogo.imagemURL}" alt="${jogo.nome}">
        <div class="fav-info">
            <h3>${jogo.nome}</h3>
            <p>${infoJogo}</p>
            <button class="remove-btn">Remover</button>
        </div>
    `;

    const removeButton = card.querySelector('.remove-btn');
    removeButton.addEventListener('click', (e) => {
        e.stopPropagation(); 
        removerFavorito(jogo.id, card);
    });

    card.addEventListener('click', () => {
        window.location.href = `detalhes.html?id=${jogo.id}`;
    });

    return card;
}

function removerFavorito(idParaRemover, cardElemento) {
    let favoritos = getFavoritos();
    favoritos = favoritos.filter(id => id.toString() !== idParaRemover.toString());
    saveFavoritos(favoritos);
    cardElemento.remove();

    if (favoritos.length === 0) {
        const gridContainer = document.querySelector('.favorites-grid');
        gridContainer.innerHTML = '<p class="empty-fav-message">Você ainda não adicionou jogos aos favoritos.</p>';
    }
}

function criarCardDeErro(id) {
    const card = document.createElement('div');
    card.className = 'favorite-card error';
    card.innerHTML = `
        <div class="fav-info">
            <h3>Erro ao carregar</h3>
            <p>Não foi possível buscar o jogo ID: ${id}</p>
        </div>
    `;
    return card;
}
