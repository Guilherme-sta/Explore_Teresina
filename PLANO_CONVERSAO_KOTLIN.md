# Plano de conversão para Kotlin — Explore Teresina

## Objetivo

Converter o app Flutter/Dart Explore Teresina em um app Android nativo Kotlin e preparar um repositório público, documentado e reproduzível para submissão ao VibeDroid · Residência em TIC 12. O formulário pede o link do repositório público Kotlin; GitHub Pages não faz parte da entrega.

## Estado levantado

- App Flutter atual em `../trabalho_final_pdm`, com onboarding, autenticação, exploração do catálogo, mapa, detalhes, favoritos e perfil.
- Firebase Auth/Firestore são usados no app Dart; há também 21 locais de demonstração embutidos no código.
- Google Maps requer chave Android própria. O app deve continuar útil sem chave com locais demonstrativos e navegação para Maps externo.
- O diretório Dart e suas alterações existentes devem permanecer intactos. A conversão ocorre nesta pasta separada.
- Fotos e créditos são copiados para o novo projeto com as atribuições originais.

## Progresso desta etapa

Implementado nesta pasta: app Compose, 21 pontos locais, busca/filtros/detalhes/mapa, login e cadastro por e-mail/senha, login Google com Credential Manager, perfil básico, leitura de catálogo e favoritos sincronizados via Firebase/Firestore. Build debug executado com sucesso após alinhar versões Kotlin/Firebase. Pendentes: onboarding e edição detalhada de perfil, além de teste em aparelho com o Firebase do responsável.

## Etapas

1. Migrar identidade visual, modelo turístico e catálogo local de demonstração.
2. Criar estrutura Android Studio/Gradle Kotlin DSL/Jetpack Compose.
3. Implementar exploração, busca, categorias, detalhes, favoritos locais, perfil e mapa Google Maps Android.
4. (Concluída nesta etapa) Integrar Firebase Auth e Firestore para autenticação, perfil básico, catálogo e favoritos com regras por usuário.
5. Documentar instalação de Android Studio/JDK/SDK, execução em emulador/aparelho, chave Maps em `local.properties`, build APK e publicação do repositório público.
6. Conferir build e segredos se o ambiente permitir. Relatar resultados observados e pendências reais.

## Critérios de aceite

- App Android nativo em Kotlin (não Flutter empacotado), com telas centrais e catálogo de demonstração.
- Mapa nativo configurável por chave local e fallback utilizável sem chave.
- Instruções em português para abrir, executar e gerar APK.
- `.gitignore` protege credenciais locais; nenhum segredo é incluído.
- README orienta a criação/publicação do repositório GitHub público, que será o link da submissão.
- Não inventar URL, build ou funcionamento de serviço não verificado.

## Segurança e escopo

A chave Maps Android é visível no app distribuído; restringi-la ao Maps SDK for Android, pacote e certificado, com cotas. Segredos de servidor e credenciais administrativas nunca entram no Git. Pages e demo web estão fora do escopo informado.\n\n
