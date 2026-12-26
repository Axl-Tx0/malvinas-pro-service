package com.example.util

import com.example.data.model.FinancialTransaction
import com.example.data.model.TransactionType
import com.example.data.model.UserSettings
import com.example.ui.viewmodel.MonthlyChartPoint
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class EnhancementsUnitTest {

  @Test
  fun escapeCsvCell_neutralizesSpreadsheetFormulaPrefixes() {
    assertEquals("\"'=SUM(A1:A5)\"", FinancialReportExporter.escapeCsvCell("=SUM(A1:A5)"))
    assertEquals("\"'+12345\"", FinancialReportExporter.escapeCsvCell("+12345"))
    assertEquals("\"'-cmd|'/C calc'!A0\"", FinancialReportExporter.escapeCsvCell("-cmd|'/C calc'!A0"))
    assertEquals("\"'@HYPERLINK\"", FinancialReportExporter.escapeCsvCell("@HYPERLINK"))
    assertEquals("\"'\tattack\"", FinancialReportExporter.escapeCsvCell("\tattack"))
  }

  @Test
  fun escapeCsvCell_escapesQuotesAndFlattensNewlines() {
    assertEquals("\"Plan \"\"Pro\"\" Mensual\"", FinancialReportExporter.escapeCsvCell("Plan \"Pro\"\nMensual"))
    assertEquals("\"Cliente Normal\"", FinancialReportExporter.escapeCsvCell("Cliente Normal"))
  }

  @Test
  fun buildCsvReport_includesUtf8BomSummaryBreakdownAndSignedRows() {
    val txIncome =
      FinancialTransaction(
        id = "tx1",
        type = TransactionType.INCOME.id,
        title = "Cobro VPN Juan",
        category = "VPN",
        amount = 10000.0,
        dateMillis = 1763942400000L,
        monthKey = "2026-11",
        notes = "=formula_note",
      )
    val txExpense =
      FinancialTransaction(
        id = "tx2",
        type = TransactionType.EXPENSE.id,
        title = "Servidor VPS",
        category = "Infraestructura",
        amount = 3500.0,
        dateMillis = 1763856000000L,
        monthKey = "2026-11",
        notes = "Pago mensual",
      )
    val csv =
      FinancialReportExporter.buildCsvReport(
        FinancialExportRequest(
          businessName = "MALVINAS PRO SERVICE",
          periodTitle = "Noviembre 2026",
          fileSlug = "2026-11",
          transactions = listOf(txIncome, txExpense),
          monthlyBreakdown =
            listOf(
              MonthlyChartPoint(
                monthKey = "2026-11",
                shortLabel = "Nov",
                fullLabel = "Noviembre 2026",
                totalIncome = 10000.0,
                totalExpenses = 3500.0,
                netBalance = 6500.0,
              )
            ),
        )
      )

    assertTrue(csv.startsWith("\uFEFF"))
    assertTrue(csv.contains("\"Ingresos totales\";10000.00"))
    assertTrue(csv.contains("\"Gastos totales\";3500.00"))
    assertTrue(csv.contains("\"Balance neto\";6500.00"))
    assertTrue(csv.contains("\"Noviembre 2026\";10000.00;3500.00;6500.00"))
    assertTrue(csv.contains("\"Cobro VPN Juan\";\"VPN\";10000.00;\"'=formula_note\""))
    assertTrue(csv.contains("\"Servidor VPS\";\"Infraestructura\";-3500.00;\"Pago mensual\""))
  }

  @Test
  fun paymentReceipt_generatesValidCodeAndFormattedWhatsAppMessage() {
    val code = WhatsAppHelper.generateReceiptCode(1763942400000L)
    assertTrue(code.startsWith("MP-"))
    assertEquals(12, code.length)

    val receipt =
      PaymentReceiptData(
        recipientName = "Carlos Gomez",
        recipientPhone = "+5491122334455",
        serviceDetail = "Plan VPN 30 días (@carlos)",
        amount = 8500.0,
        paidAtMillis = 1763942400000L,
        nextExpirationMillis = 1766534400000L,
        receiptCode = code,
      )
    val message =
      WhatsAppHelper.buildPaymentReceiptMessage(
        receipt = receipt,
        settings = UserSettings(businessName = "MALVINAS PRO SERVICE"),
      )

    assertTrue(message.contains("COMPROBANTE DE PAGO"))
    assertTrue(message.contains("MALVINAS PRO SERVICE"))
    assertTrue(message.contains(code))
    assertTrue(message.contains("Carlos Gomez"))
    assertTrue(message.contains("Plan VPN 30 días (@carlos)"))
    assertTrue(message.contains("PAGADO"))
    assertTrue(message.contains("Próximo vencimiento:"))
  }

  @Test
  fun appLockPinValidation_enforcesFourToSixDigits() {
    assertTrue(AppLockStore.isValidAppPin("1234"))
    assertTrue(AppLockStore.isValidAppPin("12345"))
    assertTrue(AppLockStore.isValidAppPin("000000"))

    assertFalse(AppLockStore.isValidAppPin(""))
    assertFalse(AppLockStore.isValidAppPin("123"))
    assertFalse(AppLockStore.isValidAppPin("1234567"))
    assertFalse(AppLockStore.isValidAppPin("12a4"))
    assertFalse(AppLockStore.isValidAppPin("12 4"))
  }

  @Test
  fun paymentDetails_rendersBlockStandaloneMessageAndVpnTemplateVariable() {
    val settings =
      UserSettings(
        businessName = "MALVINAS PRO SERVICE",
        whatsappVpnTemplate = "Hola {nombre}, monto {monto}\n\n{datos_pago}",
        paymentBankOrWallet = "Mercado Pago",
        paymentHolderName = "Axel Del Valle",
        paymentAlias = "malvinas.pro.mp",
        paymentCbuCvu = "0000003100012345678901",
        paymentLink = "https://link.mercadopago.com.ar/malvinaspro",
      )
    assertTrue(settings.hasPaymentInfo)

    val block = WhatsAppHelper.buildPaymentDetailsBlock(settings)
    assertTrue(block.contains("Mercado Pago"))
    assertTrue(block.contains("Axel Del Valle"))
    assertTrue(block.contains("malvinas.pro.mp"))
    assertTrue(block.contains("0000003100012345678901"))
    assertTrue(block.contains("https://link.mercadopago.com.ar/malvinaspro"))

    val standalone =
      WhatsAppHelper.buildStandalonePaymentInfoMessage(
        settings = settings,
        recipientName = "Carlos",
        amount = 8500.0,
        serviceDetail = "Plan VPN 30 días",
      )
    assertTrue(standalone.contains("Carlos"))
    assertTrue(standalone.contains("Plan VPN 30 días"))
    assertTrue(standalone.contains("malvinas.pro.mp"))
    assertTrue(standalone.contains("MALVINAS PRO SERVICE"))

    val vpnReminder =
      WhatsAppHelper.buildVpnReminderMessage(
        vpn =
          com.example.data.model.VpnAccount(
            clientName = "Carlos",
            vpnUsername = "carlos_vpn",
            amountToCharge = 8500.0,
            expirationMillis = 1763942400000L,
          ),
        settings = settings,
      )
    assertTrue(vpnReminder.contains("Carlos"))
    assertTrue(vpnReminder.contains("malvinas.pro.mp"))
    assertFalse(vpnReminder.contains("{datos_pago}"))

    val emptySettings = UserSettings()
    assertFalse(emptySettings.hasPaymentInfo)
    assertEquals("", WhatsAppHelper.buildPaymentDetailsBlock(emptySettings))
    assertEquals("", WhatsAppHelper.buildStandalonePaymentInfoMessage(emptySettings))
  }

  @Test
  fun githubWebFallback_extractsTagFromValidRedirectAndRejectsUntrustedOrUnsafeLocations() {
    val repo = "Axl-Tx0/malvinas-pro-service"

    assertEquals(
      "v1.0.8",
      GitHubReleaseUpdater.extractTagFromReleaseLocation(
        "https://github.com/Axl-Tx0/malvinas-pro-service/releases/tag/v1.0.8",
        repo,
      ),
    )
    assertEquals(
      "v2.1.0-beta.1",
      GitHubReleaseUpdater.extractTagFromReleaseLocation(
        "/axl-tx0/malvinas-pro-service/releases/tag/v2.1.0-beta.1",
        repo,
      ),
    )

    // Untrusted host, wrong repo, non-tag redirect, or traversal must return null
    assertEquals(
      null,
      GitHubReleaseUpdater.extractTagFromReleaseLocation(
        "https://evil.example.com/Axl-Tx0/malvinas-pro-service/releases/tag/v1.0.8",
        repo,
      ),
    )
    assertEquals(
      null,
      GitHubReleaseUpdater.extractTagFromReleaseLocation(
        "https://github.com/other/repo/releases/tag/v1.0.8",
        repo,
      ),
    )
    assertEquals(
      null,
      GitHubReleaseUpdater.extractTagFromReleaseLocation(
        "https://github.com/Axl-Tx0/malvinas-pro-service/releases",
        repo,
      ),
    )
    assertEquals(
      null,
      GitHubReleaseUpdater.extractTagFromReleaseLocation(
        "/Axl-Tx0/malvinas-pro-service/releases/tag/..%2Fsecret",
        repo,
      ),
    )
  }

  @Test
  fun githubWebFallback_extractsOnlyTrustedApkDownloadAssetFromHtml() {
    val repo = "Axl-Tx0/malvinas-pro-service"
    val html =
      """
      <ul>
        <li><a href="https://evil.example.com/Axl-Tx0/malvinas-pro-service/releases/download/v1.0.8/fake.apk">fake</a></li>
        <li><a href="/Axl-Tx0/malvinas-pro-service/archive/refs/tags/v1.0.8.zip">Source</a></li>
        <li><a href="/Axl-Tx0/malvinas-pro-service/releases/download/v1.0.8/malvinas-pro-v1.0.8.apk">APK</a></li>
      </ul>
      """.trimIndent()

    val asset = GitHubReleaseUpdater.extractApkAssetFromExpandedAssetsHtml(html, repo)
    assertEquals(
      "https://github.com/Axl-Tx0/malvinas-pro-service/releases/download/v1.0.8/malvinas-pro-v1.0.8.apk",
      asset?.first,
    )
    assertEquals("malvinas-pro-v1.0.8.apk", asset?.second)
  }

  @Test
  fun sequentialUserDetailsMessages_formatCredentialsAndVpnAccountInfo() {
    val withPassword =
      WhatsAppHelper.buildAppAccessCredentialsMessage(
        displayName = "Lucas",
        accountId = "lucas01",
        password = "Abc12345",
        businessName = "MALVINAS PRO SERVICE",
      )
    assertTrue(withPassword.contains("Lucas"))
    assertTrue(withPassword.contains("Usuario: lucas01"))
    assertTrue(withPassword.contains("Contraseña: Abc12345"))

    val reminderOnly =
      WhatsAppHelper.buildAppAccessCredentialsMessage(
        displayName = "Lucas",
        accountId = "lucas01",
        password = null,
        businessName = "MALVINAS PRO SERVICE",
      )
    assertTrue(reminderOnly.contains("Usuario: lucas01"))
    assertFalse(reminderOnly.contains("Contraseña:"))

    val vpnDetails =
      WhatsAppHelper.buildVpnAccountDetailsMessage(
        vpn =
          com.example.data.model.VpnAccount(
            clientName = "Carlos",
            vpnUsername = "carlos_vpn",
            planName = "Plan VIP 30 días",
            amountToCharge = 9000.0,
            expirationMillis = 1763942400000L,
          ),
        settings = UserSettings(businessName = "MALVINAS PRO SERVICE"),
      )
    assertTrue(vpnDetails.contains("Carlos"))
    assertTrue(vpnDetails.contains("@carlos_vpn"))
    assertTrue(vpnDetails.contains("Plan VIP 30 días"))
    assertTrue(vpnDetails.contains("método de pago"))
  }

  @Test
  fun vpnSearch_matchesAccentsUsernamePhoneDigitsAndMultiWordQueries() {
    val vpn =
      com.example.data.model.VpnAccount(
        clientName = "José María Gómez",
        vpnUsername = "jose_vip",
        planName = "Internet Ilimitado 30 días",
        clientPhone = "+54 9 11 5555-1234",
        notes = "Paga por Mercado Pago",
      )
    val blob = com.example.ui.screens.buildVpnSearchBlob(vpn)
    val digits = vpn.clientPhone.filter { it.isDigit() }

    assertTrue(com.example.ui.screens.matchesVpnSearchQuery(blob, digits, ""))
    assertTrue(com.example.ui.screens.matchesVpnSearchQuery(blob, digits, "jose"))
    assertTrue(com.example.ui.screens.matchesVpnSearchQuery(blob, digits, "GOMEZ"))
    assertTrue(com.example.ui.screens.matchesVpnSearchQuery(blob, digits, "@jose_vip"))
    assertTrue(com.example.ui.screens.matchesVpnSearchQuery(blob, digits, "jose ilimitado"))
    assertTrue(com.example.ui.screens.matchesVpnSearchQuery(blob, digits, "55551234"))
    assertTrue(com.example.ui.screens.matchesVpnSearchQuery(blob, digits, "mercado"))

    assertFalse(com.example.ui.screens.matchesVpnSearchQuery(blob, digits, "carlos"))
    assertFalse(com.example.ui.screens.matchesVpnSearchQuery(blob, digits, "jose basico"))
  }

  @Test
  fun formatters_daysUntilLocalDayFromStartMatchesExactDayDeltas() {
    val todayNoon = Formatters.localNoonMillis(2026, 10, 28)
    val startOfToday = Formatters.startOfLocalDayMillis(todayNoon)
    val tomorrowNoon = Formatters.addDaysLocalNoon(todayNoon, 1)
    val yesterdayNoon = Formatters.addDaysLocalNoon(todayNoon, -1)
    val in30Days = Formatters.addDaysLocalNoon(todayNoon, 30)

    assertEquals(0, Formatters.daysUntilLocalDayFromStart(todayNoon, startOfToday))
    assertEquals(1, Formatters.daysUntilLocalDayFromStart(tomorrowNoon, startOfToday))
    assertEquals(-1, Formatters.daysUntilLocalDayFromStart(yesterdayNoon, startOfToday))
    assertEquals(30, Formatters.daysUntilLocalDayFromStart(in30Days, startOfToday))
  }

  @Test
  fun vpnSearch_matchesStatusTag() {
    val vpn =
      com.example.data.model.VpnAccount(
        clientName = "Lucía Fernández",
        vpnUsername = "lucia_01",
        statusTag = "Paga fin de mes",
      )
    val blob = com.example.ui.screens.buildVpnSearchBlob(vpn)
    assertTrue(com.example.ui.screens.matchesVpnSearchQuery(blob, "", "fin de mes"))
    assertTrue(com.example.ui.screens.matchesVpnSearchQuery(blob, "", "lucia paga"))
  }

  @Test
  fun clientPaymentHistory_matchesLinkedClientIdAndLegacyUsernameFallback() {
    val vpn =
      com.example.data.model.VpnAccount(
        id = "vpn_abc",
        clientName = "Carlos Gomez",
        vpnUsername = "carlos_vpn",
      )
    val txLinkedNew =
      FinancialTransaction(
        id = "tx_1",
        type = TransactionType.INCOME.id,
        title = "Cliente: Carlos Gomez (@carlos_vpn)",
        amount = 9000.0,
        dateMillis = 1766534400000L,
        linkedClientId = "vpn_abc",
      )
    val txLegacyUsername =
      FinancialTransaction(
        id = "tx_2",
        type = TransactionType.INCOME.id,
        title = "Renovación @carlos_vpn",
        amount = 8000.0,
        dateMillis = 1763942400000L,
        linkedClientId = "",
      )
    val txExpenseSameId =
      FinancialTransaction(
        id = "tx_3",
        type = TransactionType.EXPENSE.id,
        title = "Reintegro @carlos_vpn",
        amount = 2000.0,
        dateMillis = 1764000000000L,
        linkedClientId = "vpn_abc",
      )
    val txOtherClient =
      FinancialTransaction(
        id = "tx_4",
        type = TransactionType.INCOME.id,
        title = "Cliente: Ana (@ana_01)",
        amount = 8500.0,
        dateMillis = 1765000000000L,
        linkedClientId = "vpn_other",
      )

    val history =
      com.example.ui.components.filterClientPaymentHistory(
        vpn = vpn,
        allTransactions = listOf(txLegacyUsername, txExpenseSameId, txOtherClient, txLinkedNew),
      )

    assertEquals(2, history.size)
    assertEquals("tx_1", history[0].id)
    assertEquals("tx_2", history[1].id)
  }

  @Test
  fun clientCsvHelper_exportsSafelyAndRoundTripsSemicolonAndCommaFormats() {
    val exp = Formatters.localNoonMillis(2026, 11, 20)
    val original =
      listOf(
        com.example.data.model.VpnAccount(
          profileType = com.example.data.model.ProfileType.PREMIUM.id,
          clientName = "Sofía Ruiz",
          vpnUsername = "sofia_01",
          clientPhone = "+5491155551234",
          planName = "Plan Grupo 30d",
          amountToCharge = 4000.0,
          expirationMillis = exp,
          isPaid = true,
          statusTag = "VIP",
          referredBy = "Lucas M.",
          notes = "=SUM(A1:A2); nota con punto y coma",
          clientSegment = com.example.data.model.VpnAccount.SEGMENT_GROUP,
        )
      )

    val exported = ClientCsvHelper.buildClientsCsv(original)
    assertTrue(exported.startsWith("\uFEFF"))
    assertTrue(exported.contains("Nombre;Usuario;Teléfono;Tipo;Plan;Monto;Vencimiento;Pagado;Etiqueta;Referido por;Notas"))
    assertTrue(exported.contains(";Grupo;"))
    // Formula prefix neutralized in CSV output (CWE-1236)
    assertTrue(exported.contains("\"'=SUM(A1:A2); nota con punto y coma\""))

    val reimported = ClientCsvHelper.parseClientsCsv(exported, profileId = "premium")
    assertEquals(1, reimported.accounts.size)
    assertEquals(0, reimported.skippedRows)
    val acc = reimported.accounts.first()
    assertEquals("Sofía Ruiz", acc.clientName)
    assertEquals("sofia_01", acc.vpnUsername)
    assertEquals("+5491155551234", acc.clientPhone)
    assertEquals("Plan Grupo 30d", acc.planName)
    assertEquals(4000.0, acc.amountToCharge, 0.01)
    assertEquals("20/12/2026", Formatters.formatDate(acc.expirationMillis))
    assertTrue(acc.isPaid)
    assertTrue(acc.isGroupClient)
    assertEquals("VIP", acc.statusTag)
    assertEquals("Lucas M.", acc.referredBy)
    assertEquals("=SUM(A1:A2); nota con punto y coma", acc.notes)

    // Also test comma-separated Excel/Sheets import without Tipo column (defaults to Individual)
    val commaCsv =
      """
      Nombre,Usuario,Telefono,Plan,Monto,Vencimiento,Pagado,Etiqueta,Notas
      "Martín, Pérez",martin_p,1144556677,Mensual,"$8.000,50",2026-12-25,NO,Paga fin de mes,"Paga el lunes"
      ,,,,,,,,
      """.trimIndent()
    val commaParsed = ClientCsvHelper.parseClientsCsv(commaCsv, profileId = "premium")
    assertEquals(',', commaParsed.detectedDelimiter)
    assertEquals(1, commaParsed.accounts.size)
    val second = commaParsed.accounts.first()
    assertEquals("Martín, Pérez", second.clientName)
    assertEquals("martin_p", second.vpnUsername)
    assertEquals(8000.50, second.amountToCharge, 0.01)
    assertEquals("25/12/2026", Formatters.formatDate(second.expirationMillis))
    assertFalse(second.isPaid)
    assertFalse(second.isGroupClient)
    assertEquals("Paga fin de mes", second.statusTag)
  }

  @Test
  fun groupMessageHelper_buildsPrivacySafeStatusListAndMonthlyAnnouncement() {
    val now = Formatters.localNoonMillis(2026, 10, 15) // 15/11/2026
    val paidClient =
      com.example.data.model.VpnAccount(
        id = "c1",
        clientName = "Ana López",
        clientPhone = "+5491199998888",
        vpnUsername = "ana_vip",
        amountToCharge = 4000.0,
        expirationMillis = Formatters.addDaysLocalNoon(now, 20),
        isPaid = true,
      )
    val dueTomorrowClient =
      com.example.data.model.VpnAccount(
        id = "c2",
        clientName = "Bruno Díaz",
        clientPhone = "+5491177776666",
        vpnUsername = "bruno_01",
        amountToCharge = 4000.0,
        expirationMillis = Formatters.addDaysLocalNoon(now, 1),
        isPaid = false,
      )
    val expiredClient =
      com.example.data.model.VpnAccount(
        id = "c3",
        clientName = "Carlos Ruiz",
        clientPhone = "+5491155554444",
        vpnUsername = "carlos_r",
        amountToCharge = 4500.0,
        expirationMillis = Formatters.addDaysLocalNoon(now, -3),
        isPaid = false,
      )
    val accounts = listOf(paidClient, dueTomorrowClient, expiredClient)
    val settings =
      UserSettings(
        businessName = "MALVINAS PRO SERVICE",
        paymentAlias = "malvinas.grupo.mp",
        paymentHolderName = "Axel Del Valle",
      )

    assertEquals(4000.0, GroupMessageHelper.detectDefaultGroupFee(accounts), 0.01)

    val counts = GroupMessageHelper.computeStatusCounts(accounts, now)
    assertEquals(1, counts.paidCount)
    assertEquals(1, counts.pendingCount)
    assertEquals(1, counts.expiredCount)

    val statusList =
      GroupMessageHelper.buildGroupStatusListMessage(
        accounts = accounts,
        settings = settings,
        scope = GroupListScope.ALL,
        includeUsername = true,
        includeExpirationDate = true,
        includePaymentFooter = true,
        nowMillis = now,
      )
    assertTrue(statusList.contains("Ana López (@ana_vip)"))
    assertTrue(statusList.contains("Bruno Díaz (@bruno_01) — vence MAÑANA"))
    assertTrue(statusList.contains("Carlos Ruiz (@carlos_r)"))
    assertTrue(statusList.contains("malvinas.grupo.mp"))
    // Phone numbers must NEVER leak into group broadcast lists
    assertFalse(statusList.contains("1199998888"))
    assertFalse(statusList.contains("1177776666"))
    assertFalse(statusList.contains("1155554444"))

    val announcement =
      GroupMessageHelper.buildGroupAnnouncementMessage(
        settings = settings,
        title = "Renovación Noviembre 2026",
        monthlyFee = 4000.0,
        durationDays = 30,
        deadlineOrRuleNote = "Plazo hasta el día 5.",
        includePaymentDetails = true,
        includeMemberCounts = true,
        counts = counts,
      )
    assertTrue(announcement.contains("RENOVACIÓN NOVIEMBRE 2026"))
    assertTrue(announcement.contains("30 días"))
    assertTrue(announcement.contains("malvinas.grupo.mp"))
    assertTrue(announcement.contains("1/3 al día"))
    assertTrue(announcement.contains("Plazo hasta el día 5."))
  }

  @Test
  fun referralHelper_ranksAmbassadorsCountsActiveAndBuildsRewardMessage() {
    val now = Formatters.localNoonMillis(2026, 10, 15) // 15/11/2026
    val referrerLucas =
      com.example.data.model.VpnAccount(
        id = "c_lucas",
        clientName = "Lucas Méndez",
        vpnUsername = "lucas_m",
        expirationMillis = Formatters.addDaysLocalNoon(now, 15),
        isPaid = true,
      )
    val referred1 =
      com.example.data.model.VpnAccount(
        id = "c_1",
        clientName = "Ana Gómez",
        vpnUsername = "ana_g",
        expirationMillis = Formatters.addDaysLocalNoon(now, 20),
        isPaid = true,
        referredBy = "Lucas Mendez", // matches without accent
      )
    val referred2 =
      com.example.data.model.VpnAccount(
        id = "c_2",
        clientName = "Bruno Pérez",
        vpnUsername = "bruno_p",
        expirationMillis = Formatters.addDaysLocalNoon(now, -2),
        isPaid = false,
        referredBy = "@lucas_m", // matches by @username
      )
    val referredExternal =
      com.example.data.model.VpnAccount(
        id = "c_3",
        clientName = "Sofía Díaz",
        vpnUsername = "sofia_d",
        expirationMillis = Formatters.addDaysLocalNoon(now, 10),
        isPaid = true,
        referredBy = "Publicidad IG",
      )

    val overview =
      ReferralHelper.buildReferralOverview(
        accounts = listOf(referrerLucas, referred1, referred2, referredExternal),
        nowMillis = now,
      )

    assertEquals(3, overview.totalReferredClients)
    assertEquals(2, overview.activeReferredClients)
    assertEquals(2, overview.totalAmbassadors)
    assertEquals(2, overview.ranking.size)

    val top = overview.ranking[0]
    assertEquals("Lucas Méndez", top.referrerName)
    assertEquals("c_lucas", top.matchedAccount?.id)
    assertEquals(2, top.totalReferred)
    assertEquals(1, top.activeReferred)
    assertEquals(listOf("Ana Gómez", "Bruno Pérez"), top.referredNames)

    val second = overview.ranking[1]
    assertEquals("Publicidad IG", second.referrerName)
    assertEquals(null, second.matchedAccount)
    assertEquals(1, second.totalReferred)
    assertEquals(1, second.activeReferred)

    val rewardMsg =
      ReferralHelper.buildReferralRewardMessage(
        referrerName = "Lucas Méndez",
        bonusDays = 15,
        newExpirationMillis = Formatters.addDaysLocalNoon(now, 30),
        totalReferred = 2,
        settings = UserSettings(businessName = "MALVINAS PRO SERVICE"),
      )
    assertTrue(rewardMsg.contains("Lucas Méndez"))
    assertTrue(rewardMsg.contains("2 amigos"))
    assertTrue(rewardMsg.contains("+15 días GRATIS"))
    assertTrue(rewardMsg.contains("MALVINAS PRO SERVICE"))

    val thanksMsg =
      ReferralHelper.buildReferralRewardMessage(
        referrerName = "Lucas Méndez",
        bonusDays = 0,
        newExpirationMillis = Formatters.addDaysLocalNoon(now, 15),
        totalReferred = 2,
        settings = UserSettings(businessName = "MALVINAS PRO SERVICE"),
      )
    assertTrue(thanksMsg.contains("GRACIAS"))
    assertTrue(thanksMsg.contains("2 amigos"))
    assertFalse(thanksMsg.contains("+0 días"))
  }

  @Test
  fun vpnSegmentsAndArchivedExclusion_workAcrossHelpers() {
    assertEquals(
      com.example.data.model.VpnAccount.SEGMENT_GROUP,
      com.example.data.model.VpnAccount.normalizeSegment("Grupo"),
    )
    assertEquals(
      com.example.data.model.VpnAccount.SEGMENT_GROUP,
      com.example.data.model.VpnAccount.normalizeSegment("group"),
    )
    assertEquals(
      com.example.data.model.VpnAccount.SEGMENT_INDIVIDUAL,
      com.example.data.model.VpnAccount.normalizeSegment("individual"),
    )
    assertEquals(
      com.example.data.model.VpnAccount.SEGMENT_INDIVIDUAL,
      com.example.data.model.VpnAccount.normalizeSegment("cualquier_cosa"),
    )

    val now = Formatters.localNoonMillis(2026, 10, 15)
    val active =
      com.example.data.model.VpnAccount(
        id = "a1",
        clientName = "Activo Grupo",
        amountToCharge = 4000.0,
        expirationMillis = Formatters.addDaysLocalNoon(now, 10),
        isPaid = true,
        clientSegment = com.example.data.model.VpnAccount.SEGMENT_GROUP,
        archived = false,
      )
    val archived =
      com.example.data.model.VpnAccount(
        id = "a2",
        clientName = "Baja Vieja",
        amountToCharge = 4000.0,
        expirationMillis = Formatters.addDaysLocalNoon(now, -20),
        isPaid = false,
        clientSegment = com.example.data.model.VpnAccount.SEGMENT_GROUP,
        archived = true,
      )

    val counts = GroupMessageHelper.computeStatusCounts(listOf(active, archived), now)
    assertEquals(1, counts.totalCount)
    assertEquals(1, counts.paidCount)
    assertEquals(0, counts.expiredCount)

    val msg =
      GroupMessageHelper.buildGroupStatusListMessage(
        accounts = listOf(active, archived),
        settings = UserSettings(businessName = "MALVINAS PRO SERVICE"),
        scope = GroupListScope.ALL,
        nowMillis = now,
      )
    assertTrue(msg.contains("Activo Grupo"))
    assertFalse(msg.contains("Baja Vieja"))
  }

  @Test
  fun bulkPriceUpdatesAndRecurringExpenses_computeExpectedResults() {
    val groupClient =
      com.example.data.model.VpnAccount(
        id = "g1",
        clientName = "Grupo 1",
        amountToCharge = 4000.0,
        clientSegment = com.example.data.model.VpnAccount.SEGMENT_GROUP,
      )
    val indivClient =
      com.example.data.model.VpnAccount(
        id = "i1",
        clientName = "Indiv 1",
        amountToCharge = 8000.0,
        clientSegment = com.example.data.model.VpnAccount.SEGMENT_INDIVIDUAL,
      )
    val archivedClient =
      com.example.data.model.VpnAccount(
        id = "arch1",
        clientName = "Archivado",
        amountToCharge = 4000.0,
        archived = true,
      )

    val fixed =
      com.example.ui.viewmodel.MainViewModel.computeBulkPriceUpdates(
        targets = listOf(groupClient, archivedClient),
        fixedAmount = 4500.0,
        percentDelta = null,
      ).toMap()
    assertEquals(1, fixed.size)
    assertEquals(4500.0, fixed["g1"]!!, 0.01)

    val pct =
      com.example.ui.viewmodel.MainViewModel.computeBulkPriceUpdates(
        targets = listOf(groupClient, indivClient, archivedClient),
        fixedAmount = null,
        percentDelta = 25.0,
      ).toMap()
    assertEquals(2, pct.size)
    assertEquals(5000.0, pct["g1"]!!, 0.01)
    assertEquals(10000.0, pct["i1"]!!, 0.01)

    val expense =
      com.example.data.model.RecurringExpense(
        id = "exp1",
        title = "VPS Principal",
        amount = 18000.0,
        dueDay = 5L,
        lastAppliedMonthKey = "2026-10",
      )
    assertTrue(expense.isAppliedForMonth("2026-10"))
    assertFalse(expense.isAppliedForMonth("2026-11"))
  }

  @Test
  fun whatsAppHelper_selectsGroupTemplateForGroupClientsAndIndividualTemplateOtherwise() {
    val tomorrow = Formatters.addDaysLocalNoon(System.currentTimeMillis(), 1)
    val settings =
      UserSettings(
        businessName = "MALVINAS PRO SERVICE",
        whatsappVpnTemplate = "INDIV {nombre} - {monto}",
        whatsappClientTemplate = "GRUPO {nombre} - {monto}",
      )
    val individual =
      com.example.data.model.VpnAccount(
        clientName = "Carlos",
        amountToCharge = 8000.0,
        expirationMillis = tomorrow,
        clientSegment = com.example.data.model.VpnAccount.SEGMENT_INDIVIDUAL,
      )
    val group =
      com.example.data.model.VpnAccount(
        clientName = "Lucía",
        amountToCharge = 4000.0,
        expirationMillis = tomorrow,
        clientSegment = com.example.data.model.VpnAccount.SEGMENT_GROUP,
      )

    val indivMsg = WhatsAppHelper.buildVpnReminderMessage(individual, settings)
    val groupMsg = WhatsAppHelper.buildVpnReminderMessage(group, settings)

    assertTrue(indivMsg.startsWith("INDIV Carlos - $8.000"))
    assertTrue(groupMsg.startsWith("GRUPO Lucía - $4.000"))
  }

  @Test
  fun cachedReminders_serializeAndParseCleanlyForBootReschedule() {
    val records =
      listOf(
        com.example.notifications.CachedReminderRecord(
          key = "exp:vpn1",
          alertType = com.example.notifications.VpnNotificationManager.ALERT_TYPE_EXPIRATION,
          itemId = "vpn1",
          triggerAtMillis = 1_765_000_000_000L,
          expirationOrTargetMillis = 1_765_086_400_000L,
          clientName = "Ana López",
          clientPhone = "+5491112345678",
          vpnUsername = "ana_01",
          amountFormatted = "$4.000",
          dateText = "07/12/2026",
          whatsAppMessage = "Hola Ana\nTu cuota es $4.000\t¡Gracias!\\ok",
          countryCode = "549",
        ),
        com.example.notifications.CachedReminderRecord(
          key = "reseller:res1",
          alertType = com.example.notifications.VpnNotificationManager.ALERT_TYPE_RESELLER,
          itemId = "res1",
          triggerAtMillis = 1_766_000_000_000L,
          expirationOrTargetMillis = 1_766_086_400_000L,
          clientName = "Lucas Rev",
          clientPhone = "+5491188887777",
          creditsCount = 20L,
          amountFormatted = "$30.000",
          dateText = "18/12/2026",
          whatsAppMessage = "Hola Lucas",
          countryCode = "549",
        ),
      )

    val serialized = com.example.notifications.VpnNotificationManager.serializeCachedReminders(records)
    val parsed = com.example.notifications.VpnNotificationManager.parseCachedReminders(serialized)

    assertEquals(2, parsed.size)
    assertEquals("exp:vpn1", parsed[0].key)
    assertEquals("Ana López", parsed[0].clientName)
    assertEquals("Hola Ana\nTu cuota es $4.000\t¡Gracias!\\ok", parsed[0].whatsAppMessage)
    assertEquals("reseller:res1", parsed[1].key)
    assertEquals(20L, parsed[1].creditsCount)
    assertEquals(0, com.example.notifications.VpnNotificationManager.parseCachedReminders("invalid-json").size)
  }

  @Test
  fun expirationAndDetailsMessages_alwaysIncludeConfiguredPaymentMethod() {
    val tomorrow = Formatters.addDaysLocalNoon(System.currentTimeMillis(), 1)
    val vpn =
      com.example.data.model.VpnAccount(
        clientName = "Marcos",
        vpnUsername = "marcos_vpn",
        planName = "Internet Ilimitado",
        amountToCharge = 8000.0,
        expirationMillis = tomorrow,
        clientSegment = com.example.data.model.VpnAccount.SEGMENT_INDIVIDUAL,
      )
    val reseller =
      com.example.data.model.Reseller(
        name = "Sofía",
        creditsCount = 10L,
        pricePerCredit = 1500.0,
        expirationMillis = tomorrow,
      )

    // 1. Default individual template includes {datos_pago} when payment method is configured
    val defaultWithPayment =
      UserSettings(
        paymentBankOrWallet = "Mercado Pago",
        paymentAlias = "malvinas.pro.mp",
      )
    val defaultReminder = WhatsAppHelper.buildVpnReminderMessage(vpn, defaultWithPayment)
    assertTrue(defaultReminder.contains("vence mañana"))
    assertTrue(defaultReminder.contains("malvinas.pro.mp"))
    assertTrue(defaultReminder.contains("Mercado Pago"))

    // 2. Legacy/custom template without {datos_pago} still appends configured payment method
    val legacyTemplateSettings =
      defaultWithPayment.copy(
        whatsappVpnTemplate = "Hola {nombre}, tu servicio vence el {vencimiento}. Total: {monto}",
      )
    val legacyReminder = WhatsAppHelper.buildVpnReminderMessage(vpn, legacyTemplateSettings)
    assertTrue(legacyReminder.contains("vence mañana"))
    assertTrue(legacyReminder.contains("malvinas.pro.mp"))

    // 3. User account details + expiration message includes configured payment details cleanly
    val userDetails = WhatsAppHelper.buildVpnAccountDetailsMessage(vpn, defaultWithPayment)
    assertTrue(userDetails.contains("@marcos_vpn"))
    assertTrue(userDetails.contains("Vencimiento:"))
    assertTrue(userDetails.contains("malvinas.pro.mp"))
    assertFalse(userDetails.contains("Enseguida te paso"))

    // 4. Reseller summary includes configured payment details cleanly
    val resellerSummary = WhatsAppHelper.buildResellerSummaryMessage(reseller, defaultWithPayment)
    assertTrue(resellerSummary.contains("Sofía"))
    assertTrue(resellerSummary.contains("malvinas.pro.mp"))
  }

  @Test
  fun onboardingGuide_tracksPerEmailKeysAndCoversAllAppSections() {
    val key1 =
      com.example.ui.components.OnboardingGuideStore.buildAccountKey(
        uid = "uid-1",
        email = "Nuevo1@Correo.com",
      )
    val key1SameCase =
      com.example.ui.components.OnboardingGuideStore.buildAccountKey(
        uid = "uid-1",
        email = "  nuevo1@correo.com ",
      )
    val key2DifferentEmail =
      com.example.ui.components.OnboardingGuideStore.buildAccountKey(
        uid = "uid-2",
        email = "nuevo2@correo.com",
      )

    assertEquals(key1, key1SameCase)
    assertFalse(key1 == key2DifferentEmail)

    val steps = com.example.ui.components.OnboardingGuideSteps.all
    assertEquals(7, steps.size)
    assertTrue(steps.all { it.buttonName.isNotBlank() && it.summary.isNotBlank() && it.highlights.isNotEmpty() })
    val routesCovered = steps.map { it.route }.toSet()
    assertTrue(com.example.ui.ROUTE_OVERVIEW in routesCovered)
    assertTrue(com.example.ui.ROUTE_VPN in routesCovered)
    assertTrue(com.example.ui.ROUTE_RESELLERS in routesCovered)
    assertTrue(com.example.ui.ROUTE_FINANCIAL_SUMMARY in routesCovered)
    assertTrue(com.example.ui.ROUTE_SETTINGS in routesCovered)
  }

  @Test
  fun tomorrowReminder_includesDatosDePagoAndBackwardCompatibleCache() {
    val tenDaysAhead = Formatters.addDaysLocalNoon(System.currentTimeMillis(), 10)
    val vpn =
      com.example.data.model.VpnAccount(
        id = "vpn-10",
        clientName = "Andrés",
        vpnUsername = "andres003",
        planName = "Plan Mensual",
        amountToCharge = 8000.0,
        expirationMillis = tenDaysAhead,
      )
    val reseller =
      com.example.data.model.Reseller(
        id = "res-10",
        name = "Lucía",
        creditsCount = 15L,
        pricePerCredit = 2000.0,
        expirationMillis = tenDaysAhead,
      )
    val settings =
      UserSettings(
        paymentBankOrWallet = "Naranja X",
        paymentHolderName = "Axel Del Valle",
        paymentAlias = "cele2706.NX",
        paymentCbuCvu = "4530000800012345678901",
        paymentLink = "https://link.ejemplo/pago",
      )

    val vpnMsg =
      WhatsAppHelper.buildVpnReminderMessage(
        vpn = vpn,
        settings = settings,
        forceTomorrowLabel = true,
      )
    assertTrue(vpnMsg.contains("(vence mañana)"))
    assertTrue(vpnMsg.contains("Datos de pago:"))
    assertTrue(vpnMsg.contains("Naranja X"))
    assertTrue(vpnMsg.contains("Axel Del Valle"))
    assertTrue(vpnMsg.contains("cele2706.NX"))
    assertTrue(vpnMsg.contains("4530000800012345678901"))
    assertTrue(vpnMsg.contains("https://link.ejemplo/pago"))

    val customTemplateMsg =
      WhatsAppHelper.buildVpnReminderMessage(
        vpn = vpn,
        settings =
          settings.copy(
            whatsappVpnTemplate = "Hola {nombre}, vence {vencimiento}. Monto {monto}",
          ),
        forceTomorrowLabel = true,
      )
    assertTrue(customTemplateMsg.contains("(vence mañana)"))
    assertTrue(customTemplateMsg.contains("Datos de pago:"))
    assertTrue(customTemplateMsg.contains("cele2706.NX"))

    val resellerMsg =
      WhatsAppHelper.buildResellerSummaryMessage(
        reseller = reseller,
        settings = settings,
        forceTomorrowLabel = true,
      )
    assertTrue(resellerMsg.contains("(vence mañana)"))
    assertTrue(resellerMsg.contains("Datos de pago:"))
    assertTrue(resellerMsg.contains("cele2706.NX"))

    val compactSummary = WhatsAppHelper.buildCompactPaymentSummary(settings)
    assertTrue(compactSummary.startsWith("Datos de pago:\n"))
    assertTrue(compactSummary.contains("Alias: cele2706.NX"))
    assertTrue(compactSummary.contains("CBU/CVU: 4530000800012345678901"))
    assertEquals("", WhatsAppHelper.buildCompactPaymentSummary(UserSettings()))
    assertEquals(
      "Datos de pago · Alias: cele2706.NX",
      com.example.notifications.VpnNotificationManager.buildOneLinePaymentHint(compactSummary),
    )

    val record =
      com.example.notifications.CachedReminderRecord(
        key = "exp:vpn-10",
        alertType = com.example.notifications.VpnNotificationManager.ALERT_TYPE_EXPIRATION,
        itemId = "vpn-10",
        triggerAtMillis = 1000L,
        expirationOrTargetMillis = 2000L,
        clientName = "Andrés",
        clientPhone = "5493854129672",
        vpnUsername = "andres003",
        amountFormatted = "$8.000",
        dateText = "14/01/2027",
        whatsAppMessage = vpnMsg,
        countryCode = "549",
        paymentSummary = compactSummary,
      )
    val serialized =
      com.example.notifications.VpnNotificationManager.serializeCachedReminders(listOf(record))
    val parsed = com.example.notifications.VpnNotificationManager.parseCachedReminders(serialized)
    assertEquals(1, parsed.size)
    assertEquals(compactSummary, parsed.first().paymentSummary)

    // Legacy 14-field record (no paymentSummary column) remains parseable
    val legacyLine =
      "v1\nexp:old\texpiration\told\t1000\t2000\tCliente\t549\tuser\t0\t$5.000\t01/01/2027\t\tHola\t549"
    val parsedLegacy =
      com.example.notifications.VpnNotificationManager.parseCachedReminders(legacyLine)
    assertEquals(1, parsedLegacy.size)
    assertEquals("", parsedLegacy.first().paymentSummary)
  }
}
