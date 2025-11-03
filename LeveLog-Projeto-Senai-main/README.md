# 🎮 Levelog — Sua Vitrine de Jogos

> Uma vitrine interativa e dinâmica para os verdadeiros entusiastas de games.

---

## 🧩 Visão Geral

**Levelog** é uma plataforma web desenvolvida para **explorar o universo dos jogos** de maneira imersiva e informativa.  
O sistema apresenta trailers, screenshots, avaliações e detalhes técnicos dos títulos mais populares do mercado — tudo atualizado em tempo real via **API RAWG.io**.

Com um **backend robusto** baseado em **Domain-Driven Design (DDD)** e um **frontend dinâmico** construído em **JavaScript puro**, o Levelog une desempenho, arquitetura limpa e uma experiência fluida para o usuário.

> Projeto desenvolvido sob supervisão do professor **Rafael Costa Pinheiro**, que ensinou e orientou as técnicas aplicadas em Java e arquitetura DDD.

---

## 🚀 Funcionalidades Principais

### 🖼️ Vitrine Dinâmica
- Carrossel inicial de *wallpapers* com jogos em destaque, gerado **dinamicamente** via API.

### 🎮 Biblioteca de Jogos
- Exibição de *cards* com imagem principal, nome e nota de cada jogo.

### 📄 Página de Detalhes
- Carregamento dinâmico de:
  - 🎥 Trailer principal e *screenshots*;
  - 📋 Descrição completa, plataformas e data de lançamento;
  - Avaliação geral e informações complementares.

### ⚡ Consumo de API Eficiente
- O backend utiliza **Spring WebFlux (WebClient)** para realizar **requisições paralelas e não bloqueantes** à API RAWG, reduzindo o tempo de resposta e aumentando a eficiência geral.

---

## 🏗️ Arquitetura e Tecnologias

### 🖥️ Backend (Java + Spring Boot)

| Tecnologia | Descrição |
|-------------|------------|
| **Java 21+** | Linguagem principal |
| **Spring Boot** | Framework base para a API REST |
| **Domain-Driven Design (DDD)** | Estruturação modular e escalável em camadas |
| **Spring WebFlux (WebClient)** | Consumo reativo e assíncrono da API RAWG |
| **Lombok** | Redução de código boilerplate em DTOs e entidades |

**Camadas da Arquitetura (DDD):**
- **Domain:** Entidades e regras de negócio  
- **Application:** Casos de uso e orquestração  
- **Infrastructure:** Integrações externas e persistência  
- **Interface (API):** Endpoints REST e DTOs

---

### 🌐 Frontend (HTML, CSS e JavaScript)

| Tecnologia | Descrição |
|-------------|------------|
| **HTML5** | Estrutura base e semântica |
| **CSS3** | Estilos e temas com variáveis CSS |
| **JavaScript (ES6+)** | Manipulação do DOM e integração com o backend |

**Destaques do Frontend:**
- Renderização **100% dinâmica** dos componentes.  
- Criação de *carrossel*, *cards* e *páginas de detalhes* via JavaScript puro.  
- Layout responsivo e personalizável.  
- Comunicação com a API backend via **fetch**.

---

### 🌍 API Externa

**[RAWG.io API](https://rawg.io/apidocs)**  
> Fonte oficial de dados, imagens, vídeos e avaliações de jogos.  
> O Levelog consome essa API para manter o conteúdo sempre atualizado em tempo real.

---

## 👥 Equipe de Desenvolvimento

| Nome | Função |
|------|---------|
| **Allan Leal** | Backend (Java / Spring Boot / WebFlux) |
| **Brayan Laines** | Backend (Java / DDD / Integração RAWG) |
| **Jose Henrique** | Backend (Java / Arquitetura DDD) |
| **Ruan Maccionil** | Frontend (HTML / CSS / JavaScript) |
| **Christian Maia** | Frontend (Carrossel / Layout / Integração API) |
| **Gabriel Mazzieri** | Consultoria Técnica e Apoio ao Desenvolvimento |
| **Prof. Rafael Costa Pinheiro** | Supervisão e ensino das técnicas Java aplicadas no projeto |
