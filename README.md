# Explore Teresina

Aplicativo Android nativo em Kotlin para conhecer pontos turísticos, culturais e de lazer de Teresina (PI). A interface usa Jetpack Compose e organiza o catálogo em busca, categorias, destaques, detalhes, mapa, locais salvos e perfil.

## Funcionalidades

- Boas-vindas em três páginas na primeira abertura.
- Cadastro, login e recuperação de senha por e-mail, além de login com Google.
- Catálogo de 21 locais de demonstração, combinado com os locais ativos do Firestore.
- Busca por nome, endereço ou categoria e filtros por categoria.
- Detalhes com horários, custo de entrada, endereço, favorito e mapa interno do local.
- “Como chegar” abre as rotas no Google Maps externo.
- Mapa com filtros, visualização normal/satélite, localização atual e pins personalizados por categoria.
- Perfil com nome, descrição, local favorito e foto da galeria ou câmera.
- Favoritos, perfil e catálogo sincronizados com o Firebase.

## Requisitos

- Android Studio com Android SDK Platform 36 e Platform Tools.
- JDK 21. No Android Studio, selecione o JBR 21 em **Settings → Build, Execution, Deployment → Build Tools → Gradle → Gradle JDK**.
- Emulador Android API 24+ ou celular Android com depuração USB.
- Acesso à internet para sincronizar Gradle, autenticar e carregar mapas.

## Configuração local

### Firebase

O app usa Firebase Authentication e Cloud Firestore. Configure um projeto Firebase seu:

1. Registre o app Android com o pacote `br.edu.ifpi.exploreteresina`.
2. Ative **Authentication → Sign-in method → Email/Password** e **Google**.
3. Execute `./gradlew.bat signingReport` e cadastre a SHA-1 de debug no Firebase.
4. Baixe o `google-services.json` do seu projeto Firebase e salve como `app/google-services.json`. Esse arquivo é ignorado pelo Git; cada clone deve usar a configuração do próprio projeto Firebase.
5. Crie o Firestore. As regras devem permitir que a conta autenticada acesse apenas `users/{uid}` e suas subcoleções. O catálogo `tourist_spots` é lido publicamente e não recebe gravações pelo app.

O app usa `users/{uid}` para perfil e `users/{uid}/favorites/{spotId}` para favoritos. A chave dentro da configuração Android do Firebase identifica o projeto e não é um segredo de autorização; proteja os dados com regras do Firestore e restrinja a chave às APIs Firebase necessárias. Nunca coloque contas de serviço, credenciais administrativas ou chaves privadas no repositório.

### Google Maps

Crie uma chave no Google Cloud, habilite **Maps SDK for Android** e restrinja a chave ao pacote `br.edu.ifpi.exploreteresina`, ao certificado de assinatura usado e à API **Maps SDK for Android**. O mapa de detalhes e o mapa principal ficam sem tiles se a chave estiver ausente ou sem autorização.

Crie `local.properties` na raiz do projeto. O arquivo é ignorado pelo Git:

```properties
sdk.dir=C:/Users/SEU_USUARIO/AppData/Local/Android/Sdk
MAPS_API_KEY=sua_chave_android
```

O Android Studio normalmente preenche `sdk.dir`. Para consultar a SHA-1 do certificado local:

```powershell
./gradlew.bat signingReport
```

Chaves cliente podem ser extraídas do APK. Restrinja-as no Google Cloud e acompanhe cotas e uso.

## Abrir, compilar e instalar

1. Abra esta pasta no Android Studio e aguarde a sincronização do Gradle.
2. Selecione um emulador ou conecte o celular com depuração USB.
3. Pressione **Run** para abrir o app.

Para gerar e instalar o APK de depuração no Windows PowerShell:

```powershell
./gradlew.bat assembleDebug
./gradlew.bat installDebug
```

O APK fica em `app/build/outputs/apk/debug/app-debug.apk`. Para Linux/macOS, use `./gradlew assembleDebug` e `./gradlew installDebug`.

Não envie `local.properties`, `app/google-services.json`, arquivos de assinatura, senhas ou chaves privadas. Um clone precisa configurar Firebase e Maps com projetos próprios para ativar esses serviços.

## Documentação do projeto

- [Plano do projeto](PLANO_PROJETO.md)
- [Prompt de manutenção](PROMPT_MANUTENCAO.md)
- [Créditos das fotografias](app/src/main/assets/CREDITOS.md)
