package com.example.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.AppDatabase
import com.example.data.AppLanguage
import com.example.data.GeminiService
import com.example.data.InvoiceReport
import com.example.data.LogRepository
import com.example.data.LogisticsReport
import com.example.data.OperationLog
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

// Invoice Presets depicting Algerian suppliers & transactions
data class InvoicePreset(
    val titleAr: String,
    val titleFr: String,
    val rawText: String
)

class MainViewModel(application: Application) : AndroidViewModel(application) {

    private val database = AppDatabase.getDatabase(application)
    private val repository = LogRepository(database.operationLogDao())

    // Language state
    private val _language = MutableStateFlow(AppLanguage.FR)
    val language: StateFlow<AppLanguage> = _language.asStateFlow()

    // Tab state
    private val _activeTab = MutableStateFlow(0) // 0: Home/Init, 1: Logistics (#1), 2: Invoice (#2), 3: Gazette (#3)
    val activeTab: StateFlow<Int> = _activeTab.asStateFlow()

    // Inputs for Logistics Analyser (#1)
    val hubFromOptions = listOf("Algiers", "Setif", "Oran", "Blida", "Skikda", "Hassi Messaoud")
    val hubToOptions = listOf("Algiers", "Setif", "Oran", "Blida", "Skikda", "Hassi Messaoud")
    val cargoOptions = listOf("cargo_industrial", "cargo_food", "cargo_medical", "cargo_consumer")
    val seasonalityOptions = listOf("regular_shift", "ramadan_shift", "eid_shift", "summer_shift")

    private val _selectedFromHub = MutableStateFlow("Algiers")
    val selectedFromHub: StateFlow<String> = _selectedFromHub.asStateFlow()

    private val _selectedToHub = MutableStateFlow("Setif")
    val selectedToHub: StateFlow<String> = _selectedToHub.asStateFlow()

    private val _selectedCargoType = MutableStateFlow("cargo_industrial")
    val selectedCargoType: StateFlow<String> = _selectedCargoType.asStateFlow()

    private val _selectedSeasonality = MutableStateFlow("regular_shift")
    val selectedSeasonality: StateFlow<String> = _selectedSeasonality.asStateFlow()

    // Logistics Outcomes
    private val _logisticsReport = MutableStateFlow<LogisticsReport?>(null)
    val logisticsReport: StateFlow<LogisticsReport?> = _logisticsReport.asStateFlow()

    // Inputs for Invoice Parser (#2)
    val invoicePresets = listOf(
        InvoicePreset(
            titleAr = "شحنة هياكل حديدية من مركب الحجار - مستوفية للشروط",
            titleFr = "Fret Sidérurgique Complexe (El Hadjar) - NIF & TVA standard",
            rawText = """
                FACTURE N°: 2026/SID-0985
                DATE: 10/06/2026
                Vendeur: Complexe Sidérurgique d'El Hadjar SPA
                Client: SARL DIASE LOGISTICS ALGERIA
                Identifiants du Fournisseur:
                NIF: 910235684125879
                NIS: 654128956325874
                RC: 16/00-0985472B26
                Article Imposition: 16278456123
                
                DÉSIGNATION DES MARCHANDISES:
                - Gouttières et poutres d'acier renforcé pour usine de Sétif.
                Montant Principal HT: 1450000.00 DZD
                TVA de 19% applicable (Produit industriel)
                calcul comptable vérifiable.
            """.trimIndent()
        ),
        InvoicePreset(
            titleAr = "شحنة قمح صلب من ديوان الحبوب بالجزائرية - معدل ضريبة مخفض",
            titleFr = "Achat Blé Dur (Office Algérien Interprof. Céréales OAIC) - TVA 9%",
            rawText = """
                OFFICE ALGÉRIEN INTERPROFESSIONNEL DES CÉRÉALES (OAIC)
                FACTURE PROVISOIRE D'APPROVISIONNEMENT N°: 443-OAIC
                Client: MINOTERIES DES HAUTS PLATEAUX SÉTIF
                NIF: 101569842125888
                NIS: 985641235648956
                RC: 19/00-1124581B19
                Article d'Imposition: 19283746152
                
                NATURE DU PRODUIT:
                - Semoule et blé dur certifié de première nécessité pour silo Blida.
                Montant Net HT: 680000.00 DZD
                Taux de TVA Réduit de 9% appliqué d'après les codes fiscaux de base.
            """.trimIndent()
        ),
        InvoicePreset(
            titleAr = "فاتورة قطع غيار آلات صناعية - خلل في البيانات الجبائية",
            titleFr = "Facture Import Équipement Hamidi - ANOMALIE fiscale détectée",
            rawText = """
                ÉTABLISSEMENTS HAMIDI INDUSTRIE - SÉTIF
                FACTURE D'ACHAT DIRECT N°: 884-HAM
                Client: ENTREPRISE DE BATIMENT ALGER
                Identifiants Fournisseur non enregistrés:
                NIF: 12345 (Numéro de NIF incomplet, à corriger d'urgence)
                NIS: Non mentionné
                RC: Inconnu
                Article Imposition: Non fourni
                
                OBJET: 
                - Pièces de transmission plastique Sétif.
                Montant HT: 450000.00 DZD
                TVA standard de 19% calculé de manière informelle.
            """.trimIndent()
        )
    )

    private val _selectedPresetIndex = MutableStateFlow(-1)
    val selectedPresetIndex: StateFlow<Int> = _selectedPresetIndex.asStateFlow()

    private val _invoiceText = MutableStateFlow("")
    val invoiceText: StateFlow<String> = _invoiceText.asStateFlow()

    // Invoice Outcomes
    private val _invoiceReport = MutableStateFlow<InvoiceReport?>(null)
    val invoiceReport: StateFlow<InvoiceReport?> = _invoiceReport.asStateFlow()

    // Gazette interactive search (#3)
    private val _gazetteSearchQuery = MutableStateFlow("")
    val gazetteSearchQuery: StateFlow<String> = _gazetteSearchQuery.asStateFlow()

    // Active loading flag
    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()

    // Live Gemini commentary text
    private val _geminiEnrichedReport = MutableStateFlow<String>("")
    val geminiEnrichedReport: StateFlow<String> = _geminiEnrichedReport.asStateFlow()

    // Database entries observed as state
    val savedLogs: StateFlow<List<OperationLog>> = repository.allLogs
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    fun switchLanguage(lang: AppLanguage) {
        _language.value = lang
    }

    fun setActiveTab(index: Int) {
        _activeTab.value = index
    }

    fun setSelectedFromHub(hub: String) {
        _selectedFromHub.value = hub
    }

    fun setSelectedToHub(hub: String) {
        _selectedToHub.value = hub
    }

    fun setSelectedCargoType(cargo: String) {
        _selectedCargoType.value = cargo
    }

    fun setSelectedSeasonality(season: String) {
        _selectedSeasonality.value = season
    }

    fun selectInvoicePreset(index: Int) {
        _selectedPresetIndex.value = index
        if (index in invoicePresets.indices) {
            _invoiceText.value = invoicePresets[index].rawText
        } else {
            _invoiceText.value = ""
        }
    }

    fun updateInvoiceText(text: String) {
        _selectedPresetIndex.value = -1 // customized
        _invoiceText.value = text
    }

    fun updateGazetteSearchQuery(query: String) {
        _gazetteSearchQuery.value = query
    }

    // Process step #1 Route optimizer and audit
    fun analyzeLogistics() {
        viewModelScope.launch {
            _isLoading.value = true
            _geminiEnrichedReport.value = ""
            
            val report = GeminiService.computeLogisticsRoute(
                from = _selectedFromHub.value,
                to = _selectedToHub.value,
                cargoType = _selectedCargoType.value,
                seasonality = _selectedSeasonality.value,
                lang = _language.value
            )
            _logisticsReport.value = report

            // Trigger AI Enrichment in background if API key is loaded
            val promptTheme = "Analyze logistics route from ${_selectedFromHub.value} to ${_selectedToHub.value} for ${_selectedCargoType.value} in Algeria under ${_selectedSeasonality.value} seasonality conds. Converted to Language: ${_language.value.name}. Reference Algerian commercial decrees."
            val instructions = "Act as DIASE Operational Expert System. Supply authoritative operations, routes, safety, and legal analysis. Use billingual expressions."
            
            val enriched = GeminiService.tryLiveGeminiCall(promptTheme, instructions)
            if (enriched.isNotEmpty()) {
                _geminiEnrichedReport.value = enriched
            }

            _isLoading.value = false
        }
    }

    // Process step #2 Invoice extracting
    fun analyzeInvoice() {
        viewModelScope.launch {
            _isLoading.value = true
            _geminiEnrichedReport.value = ""

            val textToParse = _invoiceText.value
            val presetName = if (_selectedPresetIndex.value in invoicePresets.indices) {
                invoicePresets[_selectedPresetIndex.value].titleFr
            } else {
                "Saisie manuelle"
            }

            val report = GeminiService.parseInvoiceData(
                rawText = textToParse,
                presetName = presetName,
                lang = _language.value
            )
            _invoiceReport.value = report

            // Background AI compliance validation
            val promptTheme = "Directly parse and audit this Algerian invoice for NIF/NIS/RC, standard 19% or reduced 9% TVA rates under Finance laws: \n$textToParse"
            val instructions = "You are DIASE Tax Auditor. Verify elements. Pinpoint compliance, risks, and penalties precisely in ${_language.value.name} language. Return details."
            
            val enriched = GeminiService.tryLiveGeminiCall(promptTheme, instructions)
            if (enriched.isNotEmpty()) {
                _geminiEnrichedReport.value = enriched
            }

            _isLoading.value = false
        }
    }

    // Save final reports to Room DB (#3)
    fun saveLogisticsToDatabase() {
        val r = _logisticsReport.value ?: return
        viewModelScope.launch {
            val log = OperationLog(
                logType = "LOGISTICS",
                hubFrom = _selectedFromHub.value,
                hubTo = _selectedToHub.value,
                cargoType = _selectedCargoType.value,
                seasonality = _selectedSeasonality.value,
                description = r.routingAdvice + "\n" + r.seasonalEffect,
                complianceStatus = r.complianceStatus,
                complianceRuleMatched = r.gazetteVerification,
                systemRoleConfirmation = "DIASE Expert System Active Engine Integration (#1)"
            )
            repository.insertLog(log)
        }
    }

    fun saveInvoiceToDatabase() {
        val r = _invoiceReport.value ?: return
        viewModelScope.launch {
            val log = OperationLog(
                logType = "FISCAL",
                description = r.auditNotes,
                complianceStatus = r.auditStatus,
                complianceRuleMatched = r.gazetteVerification,
                nif = r.nif,
                nis = r.nis,
                rc = r.rc,
                articleImposition = r.articleImposition,
                subtotal = r.subtotal,
                tvaRate = r.tvaRate,
                tvaAmount = r.tvaAmount,
                totalTtc = r.totalTtc,
                systemRoleConfirmation = "DIASE Expert System Active Fiscal Parser (#2)"
            )
            repository.insertLog(log)
        }
    }

    fun deleteLog(id: Int) {
        viewModelScope.launch {
            repository.deleteLogById(id)
        }
    }

    fun clearHistory() {
        viewModelScope.launch {
            repository.clearLogs()
        }
    }
}

// ViewModelFactory
class ViewModelFactory(private val application: Application) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(MainViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return MainViewModel(application) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}
