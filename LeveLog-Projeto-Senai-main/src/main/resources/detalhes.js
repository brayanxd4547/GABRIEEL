document.addEventListener('DOMContentLoaded', () => {
    
    // 1. Pega o ID da URL
    const params = new URLSearchParams(window.location.search);
    const gameId = params.get('id');

    if (!gameId) {
        document.querySelector('.main-content').innerHTML = "<h1>Erro: ID do jogo não encontrado.</h1>";
        return;
    }

    // 2. Busca os dados do jogo específico
    fetchGameDetails(gameId);

    // 3. Adiciona listener para postar comentário
    setupCommentForm(gameId);
});

/**
 * Busca os dados do jogo na API e popula a página
 */
async function fetchGameDetails(id) {
    const apiUrl = `http://localhost:8080/api/jogo/${id}`;

    try {
        const response = await fetch(apiUrl);
        if (!response.ok) {
            throw new Error('Não foi possível carregar os dados do jogo.');
        }

        const jogo = await response.json();

        // 3. Popula a página com os dados
        populateGameDetails(jogo);

    } catch (error) {
        console.error(error);
        document.querySelector('.main-content').innerHTML = `<h1>Erro ao carregar jogo: ${error.message}</h1>`;
    }
}

/**
 * Insere os dados do jogo no HTML
 */
function populateGameDetails(jogo) {
    // Popula Título
    document.querySelector('.game-title').textContent = jogo.nome;

    // Popula Descrição (Corrigido com base no Passo 2)
    const descriptionElement = document.querySelector('.game-description');
    if (jogo.description) {
         // Remove tags HTML da descrição da API
         descriptionElement.innerHTML = jogo.description;
    } else {
         descriptionElement.textContent = "Descrição não disponível.";
    }

    // Popula Meta (plataformas)
    const metaElement = document.querySelector('.game-meta');
    if (jogo.plataformas && jogo.plataformas.length > 0) {
        metaElement.textContent = jogo.plataformas.slice(0, 3).join(' | ');
    } else {
        metaElement.textContent = "Plataformas não informadas";
    }

    // Popula o Carrossel da página de detalhes
    const carouselContainer = document.querySelector('.game-detail-carousel');
    populateCarousel(carouselContainer, jogo.clipes, jogo.imagens);

    // --- NOVO: POPULA OS COMENTÁRIOS ---
    const commentsContainer = document.querySelector('.comments-list'); // Crie este container no HTML
    if (!commentsContainer) {
        // Se .comments-list não existir, vamos criar dinamicamente
        const commentsSection = document.querySelector('.comments-section');
        const list = document.createElement('div');
        list.className = 'comments-list';
        commentsSection.appendChild(list);
        populateComments(jogo.comentarios);
    } else {
        populateComments(jogo.comentarios);
    }
}

/**
 * NOVO: Popula a lista de comentários
 */
function populateComments(comentarios) {
    const commentsList = document.querySelector('.comments-list');
    commentsList.innerHTML = ''; // Limpa comentários estáticos

    if (!comentarios || comentarios.length === 0) {
        commentsList.innerHTML = '<p>Seja o primeiro a comentar!</p>';
        return;
    }

    comentarios.forEach(comentario => {
        const commentElement = document.createElement('div');
        commentElement.className = 'comment';

        // Simples avatar placeholder, já que não temos o nome/avatar do autor no DTO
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


/**
 * NOVO: Configura o formulário de comentário
 */
function setupCommentForm(gameId) {
    const commentForm = document.querySelector('.comment-form');
    const sendButton = commentForm.querySelector('.btn-enviar');
    const textArea = commentForm.querySelector('textarea');

    sendButton.addEventListener('click', async () => {
        const texto = textArea.value;
        if (!texto) {
            alert('Por favor, escreva um comentário.');
            return;
        }

        // Pega o usuário logado do localStorage (do Passo 4)
        const userLogged = JSON.parse(localStorage.getItem('userLogged'));
        if (!userLogged) {
            alert('Você precisa estar logado para comentar.');
            window.location.href = 'login.html';
            return;
        }

        const comentarioDTO = {
            jogoId: parseInt(gameId),
            texto: texto
        };

        try {
            const response = await fetch(`http://localhost:8080/api/usuario/${userLogged.id}/comentar`, {
                method: 'POST',
                headers: {
                    'Content-Type': 'application/json'
                },
                body: JSON.stringify(comentarioDTO)
            });

            if (!response.ok) {
                throw new Error('Falha ao publicar comentário.');
            }

            // Recarrega a página para ver o novo comentário
            alert('Comentário publicado!');
            location.reload();

        } catch (error) {
            console.error('Erro ao postar comentário:', error);
            alert(error.message);
        }
    });
}


/**
 * Cria o carrossel de vídeos e screenshots
 */
function populateCarousel(container, clipes, imagens) {
    container.innerHTML = ''; // Limpa os slides estáticos
    let slideIndex = 0;
    const slides = [];

    // Adiciona o primeiro clipe (se existir) como um vídeo
    if (clipes && clipes.length > 0 && clipes[0].clipeURL) {
        const clipe = clipes[0];
        const slide = document.createElement('div');
        slide.className = 'carousel-slide';
        slide.innerHTML = `
            <video class="slide-video" controls autoplay muted loop poster="${clipe.imagemPreviewURL}">
                <source src="${clipe.clipeURL}" type="video/mp4">
                Seu navegador não suporta vídeos.
            </video>
        `;
        slides.push(slide);
    }

    // Adiciona screenshots
    if (imagens && imagens.length > 0) {
        imagens.slice(0, 5).forEach(img => { // Pega até 5 screenshots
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

    // Adiciona os slides ao container
    slides.forEach(slide => container.appendChild(slide));
    slides[0].classList.add('active'); // Ativa o primeiro slide

    // Adiciona botões de navegação
    const prevBtn = document.createElement('button');
    prevBtn.className = 'carousel-btn prev';
    prevBtn.innerHTML = '❮';
    
    const nextBtn = document.createElement('button');
    nextBtn.className = 'carousel-btn next';
    nextBtn.innerHTML = '❯';

    container.appendChild(prevBtn);
    container.appendChild(nextBtn);

    // Lógica simples do carrossel
    const showSlide = (index) => {
        slides.forEach(s => s.classList.remove('active'));
        slideIndex = (index + slides.length) % slides.length;
        slides[slideIndex].classList.add('active');
    };

    prevBtn.addEventListener('click', () => showSlide(slideIndex - 1));
    nextBtn.addEventListener('click', () => showSlide(slideIndex + 1));
}