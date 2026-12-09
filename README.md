# Sonora

Sonora é um player pessoal de música desenvolvido como projeto de estudo, com foco em backend usando Java e Spring Boot.

O objetivo é construir uma aplicação completa para organizar e reproduzir uma biblioteca pessoal de músicas, com suporte futuro a playlists, favoritos, histórico de reprodução, streaming de áudio e integração com `yt-dlp` para importação de mídias autorizadas.

## Tecnologias

### Backend
- Java 21
- Spring Boot
- PostgreSQL
- Spring Data JPA
- Flyway
- Docker

### Mobile
- React Native
- Expo
- TypeScript

## Estrutura

```text
sonora/
├── backend/
├── mobile/
├── docker-compose.yml
└── README.md
```

## Modelo de dados

![Diagrama do banco de dados do Sonora](image/drawsql.webp)

## Objetivo do projeto

O Sonora também é um percurso de aprendizado: começa pelos fundamentos e avança em etapas, aplicando cada conceito ao próprio produto. A prioridade é entender e conseguir explicar o código, em vez de apenas fazê-lo funcionar.