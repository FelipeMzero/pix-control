# PixControl

[![Android CI](https://github.com/FelipeMzero/pix-control/actions/workflows/android-ci.yml/badge.svg)](https://github.com/FelipeMzero/pix-control/actions/workflows/android-ci.yml)
[![Release](https://github.com/FelipeMzero/pix-control/actions/workflows/release.yml/badge.svg)](https://github.com/FelipeMzero/pix-control/actions/workflows/release.yml)

Aplicativo Android **open-source**, **100% offline-first** e com **consumo mínimo em segundo plano** para controle financeiro pessoal via notificações Pix e gestão de dívidas parceladas.

🌐 **Site Oficial:** https://felipemzero.github.io/pix-control/  
📦 **Download do APK (Release):** https://github.com/FelipeMzero/pix-control/releases/latest

---

## Principais Recursos

- **Monitoramento mínimo em segundo plano:** Utiliza exclusivamente o `NotificationListenerService` nativo do Android (acordado sob demanda pelo sistema operacional apenas quando chega uma notificação), sem *polling* e sem serviços pesados rodando continuamente.
- **Foco estrito em Pix:** Filtra apenas os aplicativos bancários selecionados e lê somente notificações de **Pix enviado** e **Pix recebido**, ignorando compras no cartão, faturas, agendamentos e propagandas.
- **Privacidade por Design:** O aplicativo **não solicita permissão `android.permission.INTERNET`**. Todos os dados ficam exclusivamente no banco SQLite local (Room) do seu aparelho.
- **Gestão de Dívidas e Parcelas:**
  - Cadastro com **nome da dívida**, **loja onde foi comprada**, **valor** (da parcela ou total), **quantidade de parcelas**, controle de **qual parcela está** (1ª parcela ou em andamento) e **data de vencimento**.
  - Baixa rápida de parcela ou vinculação direta de um Pix enviado ao pagamento de uma dívida.
- **Design Moderno:** Material You (**Monet** dinâmico no Android 12+), cantos arredondados, fonte **Outfit** embutida e ícones vetoriais SVG.

---

## Bancos Suportados por Padrão

| Banco | Pacote Android |
| :--- | :--- |
| Nubank | `com.nu.production` |
| Banco Inter | `br.com.bancointer` |
| Itaú | `com.itau` |
| Bradesco | `com.bradesco` |
| Santander | `com.santander.app` |
| Banco do Brasil | `br.com.bb.android` |
| Caixa | `br.com.gabba.Caixa` |
| C6 Bank | `com.c6bank.app` |
| PicPay | `com.picpay` |
| Mercado Pago | `com.mercadopago.wallet` |
| Neon | `br.com.neon` |
| BTG Banking | `com.btg.pactual.banking` |

---

## Instalação

1. Baixe o arquivo **`PixControl-release.apk`** na página de [Releases](https://github.com/FelipeMzero/pix-control/releases/latest).
2. Instale o APK no seu Android (minSdk 26 / Android 8.0+).
   - **Aviso do Google Play Protect:** Como o app é distribuído fora da Play Store e utiliza `NotificationListenerService`, o Play Protect pode exibir um alerta ou bloqueio preventivo. Toque em **Mais detalhes → Instalar mesmo assim** (ou desative temporariamente *Play Store → Perfil → Play Protect → Configurações → Verificar apps com o Play Protect* e reative após instalar).
   - **Android 13+ (Configuração restrita):** Se ao ativar a permissão de notificações aparecer *"Configuração restrita"*, vá em **Configurações → Apps → PixControl → menu ⋮ (canto superior direito) → Permitir configurações restritas**.
3. Ao abrir o app, toque em **Ativar** no banner superior para conceder acesso às notificações ao **Leitor de Pix (PixControl)**.

---

## Compilação Local (Opcional)

Requer **JDK 17**, **Android SDK (API 35)** e **Gradle 8.10.2**:

```bash
gradle testDebugUnitTest
gradle assembleRelease
```

---

## Licença

Projeto de código aberto sob a licença MIT.
