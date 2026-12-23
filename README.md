# Explore Teresina — Android Kotlin

App Android nativo para explorar locais turísticos de Teresina (PI), iniciado a partir da versão Flutter/Dart original mantida no diretório `../trabalho_final_pdm`.

## O que está implementado

- Interface nativa em Kotlin com Jetpack Compose e tema roxo do projeto original.
- Exploração de locais demonstrativos, busca por nome/endereço e filtro por categoria.
- Detalhes com endereço, horário, preço, favorito e atalho para direções no Google Maps.
- Favoritos persistidos localmente no aparelho.
- Mapa Google Maps nativo com marcadores, quando há chave; sem chave, tela informa como configurar e mantém lista de locais utilizável.
- Perfil local simplificado.

O plugin Google Services e os SDKs Firebase Auth/Firestore estão configurados para o Firebase próprio registrado neste projeto. A interface Kotlin ainda não migrou login, cadastro/onboarding nem a leitura e gravação de perfil, catálogo e favoritos no Firestore; até essa etapa, o app continua usando os dados e favoritos locais.

## Requisitos

- Android Studio atual com Android SDK Platform 36, Platform Tools e Build Tools instalados.
- JDK 17 (o Android Studio pode usar o JBR embutido).
- Emulador Android API 24+ ou dispositivo físico com depuração USB.
- Internet para baixar dependências Gradle e usar os tiles do Google Maps.

## Abrir e executar

1. Abra o Android Studio e escolha **Open**; selecione esta pasta (`Explore_Teresina_Kotlin`).
2. Aguarde a sincronização do Gradle e aceite instalar SDK/build tools se solicitado.
3. (Opcional) configure o Google Maps conforme a seção abaixo.
4. Selecione um emulador ou conecte um aparelho com depuração USB e pressione **Run**.

No Windows PowerShell, também é possível compilar a partir desta pasta:

```powershell
./gradlew.bat assembleDebug
```

APK debug: `app/build/outputs/apk/debug/app-debug.apk`. Instalação com dispositivo conectado:

```powershell
./gradlew.bat installDebug
```

No Linux/macOS: `./gradlew assembleDebug`.

## Google Maps Android

Crie um projeto Google Cloud seu, habilite **Maps SDK for Android** e gere uma chave dedicada. Restrinja a chave à API Maps SDK for Android, ao pacote `br.edu.ifpi.exploreteresina` e à impressão digital SHA-1/SHA-256 do certificado usado. A chave instalada num aplicativo pode ser extraída; restrições e cotas são necessárias.

Crie `local.properties` na raiz deste projeto (o arquivo é ignorado pelo Git) e adicione:

```properties
sdk.dir=C:\\Users\\SEU_USUARIO\\AppData\\Local\\Android\\Sdk
MAPS_API_KEY=sua_chave_android
```

O Android Studio normalmente preenche `sdk.dir`. Sem `MAPS_API_KEY`, o mapa deixa uma orientação de configuração e permite selecionar locais demonstrativos.

Para obter a assinatura debug no Windows:

```powershell
./gradlew.bat signingReport
```

## Firebase

O projeto Gradle já aplica o plugin Google Services e declara Firebase BoM, Authentication e Cloud Firestore. `app/google-services.json` precisa corresponder ao app `br.edu.ifpi.exploreteresina`.

No Firebase Console, habilite **Authentication → Sign-in method → Email/Password** e crie um banco em **Firestore Database**. Use regras que permitam ao usuário autenticado acessar somente `users/{uid}` e suas subcoleções; para o catálogo `tourist_spots`, permita leitura pública e bloqueie gravação pelo app cliente. Cadastre os pontos no console ou importe os dados demonstrativos. O SDK já está configurado, mas a interface atual ainda não chama Firebase Auth/Firestore; login, registro, perfil e favoritos sincronizados são etapas de implementação futuras.

O `google-services.json` contém configuração cliente e identificadores do projeto, não credenciais administrativas. Nunca adicione arquivos de conta de serviço, chaves privadas ou credenciais de servidor ao repositório. Regras do Firestore continuam obrigatórias para proteger os dados.

## Publicar repositório público (GitHub)

A pasta já está separada do projeto Dart. Depois de revisar o conteúdo e escolher seu nome no GitHub, crie um repositório público vazio, por exemplo `Explore-Teresina-Kotlin`. No PowerShell, dentro desta pasta, use o endereço real do seu repositório:

```powershell
git init
git add .
git status
git commit -m "feat: cria app Explore Teresina em Kotlin"
git branch -M main
git remote add origin https://github.com/SEU-USUARIO/Explore-Teresina-Kotlin.git
git push -u origin main
```

Não inclua `local.properties`, chaves, arquivos de assinatura ou senhas. Depois do push, abra a página do repositório GitHub público e use **essa URL** no campo “Link de um app Android que você desenvolveu”. Pages não é necessário para esse requisito.

## Estrutura

```text
app/google-services.json                                      # configuração cliente Firebase do app Android
app/src/main/java/br/edu/ifpi/exploreteresina/MainActivity.kt  # telas e dados demonstrativos
app/src/main/res/drawable-nodpi/                              # fotos locais licenciadas
app/src/main/assets/CREDITOS.md                               # atribuições das fotografias
PLANO_CONVERSAO_KOTLIN.md                                     # escopo da migração
PROMPT_CONVERSAO_KOTLIN.md                                    # prompt de trabalho
```

## Licenças e fotografias

Consulte [`app/src/main/assets/CREDITOS.md`](app/src/main/assets/CREDITOS.md). As fotos derivadas preservam as atribuições e licenças indicadas no projeto original.\n\n