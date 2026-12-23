# PixControl (Open-Source)

Aplicativo Android **open-source**, **100% offline-first** (sem permissão `INTERNET`) e com consumo mínimo em segundo plano para controle financeiro pessoal:

- **Leitura passiva de Pix:** Utiliza exclusivamente o `NotificationListenerService` nativo do Android (acordado sob demanda pelo sistema operacional) apenas para os aplicativos bancários selecionados, filtrando somente **Pix enviados** e **Pix recebidos**.
- **Gestão de Dívidas e Parcelas:** Cadastro de compras parceladas com **nome da dívida**, **loja**, **valor** (da parcela ou total), **quantidade de parcelas**, controle de **qual parcela está** (1ª ou em andamento), **data de vencimento** e baixa manual ou vinculada a um Pix enviado.

## Compilação Automática (GitHub Actions)

O workflow em [android-ci.yml](.github/workflows/android-ci.yml) executa automaticamente em cada push:
1. `gradle testDebugUnitTest` (testes do parser de Pix e cálculo de parcelas)
2. `gradle assembleDebug` (gera `app-debug.apk` nos Artifacts da execução)
