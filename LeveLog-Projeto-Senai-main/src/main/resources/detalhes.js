document.addEventListener('DOMContentLoaded', () => {
    const params = new URLSearchParams(window.location.search);
    const gameId = params.get('id');

    if (!gameId) {
        document.querySelector('.main-content').innerHTML = "<h1>Erro: ID do jogo não encontrado.</h1>";
        return;
    }

    fetchGameDetails(gameId);
    setupCommentForm(gameId);
    setupBotaoFavorito(gameId);
});

async function fetchGameDetails(id) {
    const apiUrl = `http://localhost:8080/api/jogo/${id}`;

    try {
        const response = await fetch(apiUrl);
        if (!response.ok) {
            throw new Error('Não foi possível carregar os dados do jogo.');
        }

        const jogo = await response.json();
        populateGameDetails(jogo);

    } catch (error) {
        console.error(error);
        document.querySelector('.main-content').innerHTML = `<h1>Erro ao carregar jogo: ${error.message}</h1>`;
    }
}

function populateGameDetails(jogo) {
    document.querySelector('.game-title').textContent = jogo.nome;

    const descriptionElement = document.querySelector('.game-description');
    if (jogo.description) {
         descriptionElement.innerHTML = jogo.description;
    } else {
         descriptionElement.textContent = "Descrição não disponível.";
    }

    const metaElement = document.querySelector('.game-meta');
    if (jogo.plataformas && jogo.plataformas.length > 0) {
        metaElement.textContent = jogo.plataformas.slice(0, 3).join(' | ');
    } else {
        metaElement.textContent = "Plataformas não informadas";
    }

    const carouselContainer = document.querySelector('.game-detail-carousel');
    populateCarousel(carouselContainer, jogo.clipes, jogo.imagens);

    let commentsContainer = document.querySelector('.comments-list'); 
    if (!commentsContainer) {
        const commentsSection = document.querySelector('.comments-section');
        const list = document.createElement('div');
        list.className = 'comments-list';
        commentForm = document.querySelector('.comment-form');
        commentForm.insertAdjacentElement('afterend', list);
        populateComments(jogo.comentarios);
    } else {
        populateComments(jogo.comentarios);
    }
}

function populateComments(comentarios) {
    const commentsList = document.querySelector('.comments-list');
    commentsList.innerHTML = '';

    if (!comentarios || comentarios.length === 0) {
        commentsList.innerHTML = '<p style="text-align: center; margin-top: 20px;">Seja o primeiro a comentar!</p>';
        return;
    }

    comentarios.forEach(comentario => {
        const commentElement = document.createElement('div');
        commentElement.className = 'comment';
        commentElement.innerHTML = `
            <img src="https://ui-avatars.com/api/?name=User+${comentario.autorId}&background=random" alt="Avatar" class="comment-avatar">
            <div class="comment-content">
                <strong>Usuário #${comentario.autorId}</strong>
                <p>${comentario.texto}</p>
                <span class="comment-date">${new Date(comentario.horaPublicacao).toLocaleString()}</span>
            </div>
        `;
        commentsList.appendChild(commentElement);
    });
}

function setupCommentForm(gameId) {
    const commentForm = document.querySelector('.comment-form');
    if (!commentForm) return;

    const sendButton = commentForm.querySelector('.btn-enviar');
    const textArea = commentForm.querySelector('textarea');

    sendButton.addEventListener('click', async () => {
        const texto = textArea.value;
        if (!texto) {
            alert('Por favor, escreva um comentário.');
            return;
        }

        const userId = localStorage.getItem('userId');
        if (!userId) {
            alert('Você precisa estar logado para comentar.');
            window.location.href = 'login.html';
            return;
        }

        // Busca o usuário no backend
        let usuario;
        try {
            const response = await fetch(`http://localhost:8080/api/usuario/${userId}`);
            if (!response.ok) throw new Error("Usuário não encontrado");
            usuario = await response.json();
        } catch (error) {
            alert("Erro ao buscar dados do usuário.");
            console.error(error);
            return;
        }

        const comentarioDTO = {
            jogoId: parseInt(gameId),
            texto: texto
        };

        // Envia o comentário usando o ID do usuário
        try {
            const response = await fetch(`http://localhost:8080/api/usuario/${usuario.id}/comentar`, {
                method: 'POST',
                headers: { 'Content-Type': 'application/json' },
                body: JSON.stringify(comentarioDTO)
            });

            if (!response.ok) throw new Error('Falha ao publicar comentário.');
            alert('Comentário publicado!');
            location.reload();

        } catch (error) {
            console.error('Erro ao postar comentário:', error);
            alert(error.message);
        }
    });
}

function populateCarousel(container, clipes, imagens) {
    container.innerHTML = '';
    let slideIndex = 0;
    const slides = [];

    if (clipes && clipes.length > 0 && clipes[0].clipeURL) {
        const clipe = clipes[0];
        const slide = document.createElement('div');
        slide.className = 'carousel-slide';
        slide.innerHTML = `
            <video class="slide-video" controls autoplay muted loop poster="${clipe.imagemPreviewURL}">
                <source src="${clipe.clipeURL}" type="video/mp4">
            </video>
        `;
        slides.push(slide);
    }

    if (imagens && imagens.length > 0) {
        imagens.slice(0, 5).forEach(img => {
            const slide = document.createElement('div');
            slide.className = 'carousel-slide';
            slide.innerHTML = `<img src="${img.imagemURL}" alt="Screenshot do Jogo">`;
            slides.push(slide);
        });
    }

    if (slides.length === 0) {
        container.innerHTML = "<p>Nenhuma mídia encontrada.</p>";
        return;
    }

    slides.forEach(slide => container.appendChild(slide));
    slides[0].classList.add('active');

    const prevBtn = document.createElement('button');
    prevBtn.className = 'carousel-btn prev';
    prevBtn.innerHTML = '❮';
    
    const nextBtn = document.createElement('button');
    nextBtn.className = 'carousel-btn next';
    nextBtn.innerHTML = '❯';

    container.appendChild(prevBtn);
    container.appendChild(nextBtn);

    const showSlide = (index) => {
        slides.forEach(s => s.classList.remove('active'));
        slideIndex = (index + slides.length) % slides.length;
        slides[slideIndex].classList.add('active');
    };

    prevBtn.addEventListener('click', () => showSlide(slideIndex - 1));
    nextBtn.addEventListener('click', () => showSlide(slideIndex + 1));
}

function setupBotaoFavorito(gameId) {
    const btnFavorito = document.getElementById('btn-favorito');
    if (!btnFavorito) {
        console.warn("Botão 'btn-favorito' não foi encontrado.");
        return;
    }

    verificarEstadoFavorito(gameId);
    btnFavorito.addEventListener('click', () => {
        toggleFavorito(gameId);
    });
}

function getFavoritos() {
    return JSON.parse(localStorage.getItem('favoritos')) || [];
}

function saveFavoritos(favoritos) {
    localStorage.setItem('favoritos', JSON.stringify(favoritos));
}

function toggleFavorito(id) {
    let favoritos = getFavoritos();
    const icon = document.querySelector('#btn-favorito i');
    if (!icon) return;

    const idString = id.toString();
    
    if (favoritos.map(String).includes(idString)) {
        favoritos = favoritos.filter(favId => favId.toString() !== idString);
        icon.classList.remove('fa-solid');
        icon.classList.add('fa-regular');
    } else {
        favoritos.push(idString);
        icon.classList.remove('fa-regular');
        icon.classList.add('fa-solid');
    }
    
    saveFavoritos(favoritos);
}

function verificarEstadoFavorito(id) {
    const favoritos = getFavoritos();
    const icon = document.querySelector('#btn-favorito i');
    if (!icon) return;

    const idString = id.toString();

    if (favoritos.map(String).includes(idString)) {
        icon.classList.remove('fa-regular');
        icon.classList.add('fa-solid');
    } else {
        icon.classList.remove('fa-solid');
        icon.classList.add('fa-regular');
    }
}
