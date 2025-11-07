const API_BASE = 'http://localhost:8080/api';
const USER_ID = 1; // <-- coloque aqui o ID do usuário logado

document.addEventListener('DOMContentLoaded', () => {
    carregarFavoritos();
});

// Função para buscar os favoritos da API
async function getFavoritos() {
    try {
        const response = await fetch(`${API_BASE}/usuario/${USER_ID}/favoritados`);
        if (!response.ok) throw new Error('Falha ao buscar favoritos do servidor');
        const favoritos = await response.json();
        // supondo que a API retorna um array de IDs ou objetos com id do jogo
        return favoritos.map(f => f.id || f.jogoId || f);
    } catch (error) {
        console.error('Erro ao buscar favoritos:', error);
        return [];
    }
}

// Função para adicionar um favorito na API
async function addFavorito(idJogo) {
    try {
        const response = await fetch(`${API_BASE}/usuario/${USER_ID}/favoritar`, {
            method: 'POST',
            headers: { 'Content-Type': 'application/json' },
            body: JSON.stringify({ idJogo })
        });
        if (!response.ok) throw new Error('Falha ao adicionar favorito');
        console.log(`Jogo ${idJogo} favoritado com sucesso!`);
    } catch (error) {
        console.error('Erro ao favoritar:', error);
    }
}

// Função para remover favorito da API
async function removerFavorito(idParaRemover, cardElemento) {
    try {
        const response = await fetch(`${API_BASE}/usuario/${USER_ID}/favoritar/${idParaRemover}`, {
            method: 'DELETE'
        });
        if (!response.ok) throw new Error('Falha ao remover favorito');
        console.log(`Jogo ${idParaRemover} removido dos favoritos`);

        cardElemento.remove();

        const gridContainer = document.querySelector('.favorites-grid');
        const cardsRestantes = gridContainer.querySelectorAll('.favorite-card');
        if (cardsRestantes.length === 0) {
            gridContainer.innerHTML = '<p class="empty-fav-message">Você ainda não adicionou jogos aos favoritos.</p>';
        }

    } catch (error) {
        console.error('Erro ao remover favorito:', error);
    }
}

// Carrega os favoritos e monta os cards
async function carregarFavoritos() {
    const gridContainer = document.querySelector('.favorites-grid');
    if (!gridContainer) {
        console.error("Container .favorites-grid não foi encontrado!");
        return;
    }

    gridContainer.innerHTML = '';

    const idsFavoritos = await getFavoritos();

    if (!idsFavoritos || idsFavoritos.length === 0) {
        gridContainer.innerHTML = '<p class="empty-fav-message">Você ainda não adicionou jogos aos favoritos.</p>';
        return;
    }

    for (const id of idsFavoritos) {
        try {
            const response = await fetch(`${API_BASE}/jogo/${id}`);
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