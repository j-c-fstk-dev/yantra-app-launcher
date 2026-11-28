# Yantra pessoal para Android

Na variante proDebug, digite `look` ou abra **settings → Aparência**.
Os valores são salvos no aparelho. A prévia mostra a fonte local, as cores e a foto escolhida.
Para ver o papel de parede do sistema, volte ao launcher.

| Comando | Ação |
| --- | --- |
| `look` / `look help` | Abrir Aparência / consultar a ajuda |
| `look background #101418` | Usar fundo sólido dessa cor |
| `look text #E6EDF3` | Texto de resultados |
| `look accent #8DDBA5` | Colorir juntos o prompt, a entrada e o comando executado |
| `look input #8DDBA5` / `look command #90CAF9` | Colorir a entrada ou o comando separadamente |
| `look suggestion #FFFFFF` / `look bar #263238` | Texto e fundo da barra de sugestões |
| `look success #81C784` / `look error #FF7373` / `look warning #FFC766` | Cores das mensagens |
| `look photo` | Escolher foto e recortar para o launcher |
| `look mode solid` / `look mode system` | Voltar à cor sólida ou mostrar o papel de parede do Android |
| `look dim 45` | Escurecimento da foto ou do wallpaper do Android, de 0 a 100% |
| `look font-import` / `look fonts` | Importar um TTF offline ou listar os arquivos disponíveis |
| `look font Minha Fonte.ttf` / `look font default` | Aplicar a fonte pelo nome completo ou restaurar Source Code Pro |
| `look size 18` | Tamanho de 8 a 48 sp |

As cores aceitam RRGGBB ou AARRGGBB, com ou sem #. A lista reconhece maiúsculas e espaços nos nomes de arquivo.

## Instalação

Baixe Yantra-Pessoal.apk da pré-release pessoal, abra o arquivo no Android e permita a instalação por esse aplicativo se o aparelho solicitar. Para tornar o launcher padrão, selecione Yantra Debug em Configurações → Apps → Apps padrão → App de início. A variante usa o pacote com.coderGtm.yantra.pro.debug.

### Build no computador

Use o JDK 21 e o SDK Android 37.0. Abra o projeto no Android Studio para configurar sdk.dir em local.properties e acrescente as quatro propriedades do README (valores ilustrativos são suficientes para testar a aparência). Compile e instale com o celular conectado por USB e a depuração autorizada:

```bash
./gradlew :app:installProDebug
```

Para gerar apenas o arquivo, use `./gradlew :app:assembleProDebug`. O APK fica em app/build/outputs/apk/pro/debug/. Para atualizar mantendo as configurações, use sempre a mesma chave de assinatura. Builds locais reutilizam a chave de debug desse computador. O workflow de pré-release usa uma chave de debug temporária por execução.
