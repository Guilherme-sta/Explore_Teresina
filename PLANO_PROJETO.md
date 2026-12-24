# Plano do projeto Explore Teresina

## Objetivo

Manter um aplicativo Android nativo para ajudar visitantes a descobrir pontos turísticos, culturais e de lazer de Teresina, com catálogo pesquisável, mapas, favoritos e perfil autenticado.

## Escopo funcional

- Onboarding local apresentado na primeira abertura.
- Login, cadastro, recuperação de senha e autenticação Google pelo Firebase Authentication.
- Catálogo local de demonstração combinado com os locais ativos do Cloud Firestore.
- Pesquisa por nome, endereço e categoria, filtros, locais em destaque e detalhes com horário, custo e endereço.
- Favoritos por conta, sincronizados no Firestore.
- Google Maps Android com pins por categoria, filtro, modo satélite e localização atual, condicionados à configuração de uma chave válida.
- Mapa de localização dentro dos detalhes; ação “Como chegar” delegada ao Google Maps externo.
- Perfil com edição de nome, descrição, lugar favorito e foto.

## Estrutura principal

- `app/src/main/java/br/edu/ifpi/exploreteresina/`: telas Compose, autenticação, catálogo, mapas e perfil.
- `app/src/main/res/drawable-nodpi/`: fotografias, logotipo e pins do mapa.
- `app/src/main/res/mipmap-*`: ícones do aplicativo para densidades Android.
- `app/google-services.json`: configuração local do Firebase; ignorada pelo Git e fornecida por cada clone.
- `README.md`: instalação, configuração local e uso.

## Configuração e segurança

- Usar JDK 21 e Android SDK Platform 36.
- Manter a chave Maps local em `local.properties`, ignorado pelo Git; restringir por pacote, assinatura e API.
- Manter `app/google-services.json` local e ignorado pelo Git; cada clone usa seu projeto Firebase. A chave Firebase de cliente é pública por design e não substitui regras de segurança.
- Proteger perfis e favoritos pelas regras do Firestore, limitando cada conta ao documento `users/{uid}` e suas subcoleções.
- Não versionar chaves privadas, credenciais administrativas nem arquivos de assinatura.

## Verificação

Gerar o APK debug com `./gradlew.bat assembleDebug`. O build valida a compilação e empacotamento; login, permissões de localização, regras Firebase e autorização da chave Maps também devem ser conferidos no dispositivo configurado.
