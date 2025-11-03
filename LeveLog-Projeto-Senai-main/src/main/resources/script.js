document.addEventListener('DOMContentLoaded', () => {

  // --- PARTE 1: LÓGICA DO CARROSSEL (WALLPAPER) ---
  let currentSlide = 0;
  let autoplayInterval;

  const slides = document.querySelectorAll('.carousel-slide');
  const indicators = document.querySelectorAll('.carousel-indicator');
  const totalSlides = slides.length; // Isso agora será 5, por causa do HTML corrigido

  const prevBtn = document.querySelector('.carousel-nav.prev');
  const nextBtn = document.querySelector('.carousel-nav.next');
  const carouselContainer = document.querySelector('.carousel-container');

  function showSlide(index) {
    if (totalSlides === 0) return;
    slides.forEach(slide => slide.classList.remove('active'));
    indicators.forEach(indicator => indicator.classList.remove('active'));
    currentSlide = (index + totalSlides) % totalSlides;
    if (slides[currentSlide]) {
        slides[currentSlide].classList.add('active');
    }
    if (indicators[currentSlide]) {
      indicators[currentSlide].classList.add('active');
    }
  }

  function nextSlide() {
    showSlide(currentSlide + 1);
  }

  function prevSlide() {
    showSlide(currentSlide - 1);
  }

  function startAutoplay() {
    stopAutoplay();
    autoplayInterval = setInterval(nextSlide, 7000);
  }

  function stopAutoplay() {
    if (autoplayInterval) clearInterval(autoplayInterval);
  }

  if (prevBtn) {
    prevBtn.addEventListener('click', () => {
      prevSlide();
      startAutoplay();
    });
  }

  if (nextBtn) {
    nextBtn.addEventListener('click', () => {
      nextSlide();
      startAutoplay();
    });
  }

  indicators.forEach((indicator, index) => {
    indicator.addEventListener('click', () => {
      showSlide(index);
      startAutoplay();
    });
  });

  if (totalSlides > 0) startAutoplay();

  if (carouselContainer) {
    carouselContainer.addEventListener('mouseenter', stopAutoplay);
    carouselContainer.addEventListener('mouseleave', startAutoplay);
  }

  // --- PARTE 2: LÓGICA DA GRADE DE CARDS ---

  // Sua nova lista de 5 IDs
  const gameIds = [
    3272,
    7689,
    802,
    3939,
    28,   // Red Dead Redemption 2
    3070, // The Elder Scrolls V: Skyrim
    3192, // Minecraft
    422,  // Celeste
    1030  // Among Us
  ];

  const gridContainer = document.getElementById('main-game-grid');

  // --- PARTE 3: POPULAR AMBOS (CARROSSEL E GRADE) ---
  
  if (gridContainer && slides.length > 0) {
    // Para cada ID, busca o jogo e popula os dois lugares
    gameIds.forEach((id, index) => {
      // 'index' (0-4) é usado para saber qual slide popular
      carregarJogoParaIndex(id, index, gridContainer);
    });
  }

  // --- PARTE 4: MODO CLARO/ESCURO (Mantido) ---
  const themeToggle = document.getElementById("themeToggle");
  if (themeToggle) {
    themeToggle.addEventListener("click", () => {
      document.body.classList.toggle("light");
      const isLight = document.body.classList.contains("light");
      themeToggle.textContent = isLight ? "🌞 Modo Claro" : "🌙 Modo Escuro";
      localStorage.setItem("theme", isLight ? "light" : "dark");
    });

    const savedTheme = localStorage.getItem("theme");
    if (savedTheme === "light") {
      document.body.classList.add("light");
      themeToggle.textContent = "🌞 Modo Claro";
    }
  }

}); // Fim do 'DOMContentLoaded'


/**
 * FUNÇÃO CENTRAL HÍBRIDA
 * Busca os dados de UM jogo UMA VEZ.
 * Popula o CARROSSEL (wallpaper) E a GRADE (card).
 */
async function carregarJogoParaIndex(gameId, index, gridContainer) {
  const apiUrl = `http://localhost:8080/api/jogo/${gameId}`;
  
  try {
    const response = await fetch(apiUrl);
    if (!response.ok) {
      console.error(`Erro ao buscar jogo ${gameId}: ${response.statusText}`);
      return;
    }

    const jogo = await response.json();

    // 1. Popula o Carrossel (Wallpaper)
    // O seletor do slide é #slide01, #slide02, etc.
    const slideSelector = `#slide${(index + 1).toString().padStart(2, '0')}`;
    atualizarSlideComImagem(jogo, slideSelector);

    // 2. Popula a Grade de Cards
    const cardElement = criarCardDoJogo(jogo);
    gridContainer.appendChild(cardElement);

  } catch (error) {
    console.error(`Falha ao carregar dados do jogo ${gameId}:`, error);
  }
}

/**
 * HELPER 1: Popula o slide do carrossel (O código que "sumiu")
 */
function atualizarSlideComImagem(jogo, slideSelector) {
  const slideElement = document.querySelector(slideSelector);
  if (!slideElement) return;
  
  slideElement.innerHTML = '';
  slideElement.style.backgroundImage = `url(${jogo.imagemURL || ''})`;
  slideElement.style.backgroundSize = 'cover';
  slideElement.style.backgroundPosition = 'center';
}

/**
 * HELPER 2: Cria o card para a grade (O código novo)
 */
function criarCardDoJogo(jogo) {
  const cardLink = document.createElement('a');
  cardLink.className = 'game-card';
  cardLink.href = `detalhes.html?id=${jogo.id}`;

  const cardImage = document.createElement('div');
  cardImage.className = 'game-card-image';
  cardImage.style.backgroundImage = `url(${jogo.imagemURL})`;
  
  const cardInfo = document.createElement('div');
  cardInfo.className = 'game-card-info';

  const gameTitle = document.createElement('h3');
  gameTitle.textContent = jogo.nome;

  const gameRating = document.createElement('p');
  gameRating.textContent = `⭐ ${jogo.avaliacao ? jogo.avaliacao.toFixed(2) : 'N/A'}`;

  cardInfo.appendChild(gameTitle);
  cardInfo.appendChild(gameRating);
  
  cardLink.appendChild(cardImage);
  cardLink.appendChild(cardInfo);

  return cardLink;
}