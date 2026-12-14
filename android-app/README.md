# Roku Apple Launcher — Android

Projeto Android independente. O projeto Roku original permanece separado.

Inclui interface Jetpack Compose, campo de IP e ID do aplicativo, teste de conexão, controles ECP básicos e botão para cancelar a solicitação HTTP em andamento no celular.

## APK
O workflow `.github/workflows/build-android.yml` compila o APK. No GitHub, abra **Actions**, selecione a execução mais recente e baixe o artefato `Roku-Apple-Launcher`.

## Limitações
A documentação oficial Roku descreve ECP na porta 8060, mas também registra restrições para comandos enviados por plataformas de terceiros, inclusive aplicativos móveis. Alguns comandos podem ser rejeitados conforme o modelo e a versão do Roku OS.

Cancelar interrompe a solicitação HTTP no Android; não garante parar um app que a Roku já começou a abrir. Celular e Roku precisam estar na mesma rede Wi-Fi.

Documentação: https://developer.roku.com/dev/docs/external-control-api
