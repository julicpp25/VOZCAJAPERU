package com.notiyape.app

import android.Manifest
import android.accounts.AccountManager
import android.app.Activity
import android.app.AlertDialog
import android.app.DatePickerDialog
import android.content.ClipData
import android.content.ClipboardManager
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.content.res.ColorStateList
import android.content.res.Configuration
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.util.Base64
import java.io.ByteArrayOutputStream
import java.io.File
import java.io.FileOutputStream
import com.google.zxing.BinaryBitmap
import com.google.zxing.RGBLuminanceSource
import com.google.zxing.common.HybridBinarizer
import com.google.zxing.qrcode.QRCodeReader
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.graphics.drawable.RippleDrawable
import android.media.AudioManager
import android.media.ToneGenerator
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.os.PowerManager
import android.provider.Settings
import android.service.notification.NotificationListenerService
import android.speech.tts.TextToSpeech
import android.view.Gravity
import android.view.KeyEvent
import android.view.MotionEvent
import android.view.View
import android.view.WindowManager
import android.view.inputmethod.EditorInfo
import android.view.inputmethod.InputMethodManager
import android.widget.*
import com.google.firebase.messaging.FirebaseMessaging
import com.google.zxing.BarcodeFormat
import com.google.zxing.qrcode.QRCodeWriter
import kotlinx.coroutines.*
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONArray
import org.json.JSONObject
import java.text.SimpleDateFormat
import java.util.*

class MainActivity : Activity(), TextToSpeech.OnInitListener {

    private val SERVIDOR_URL = "https://script.google.com/macros/s/AKfycbw0_0UBYuP2yVjPHOmMDyLlehzvT41nuJPPCOnRw2Zd1V1Y57xI2nHUyVI1nSBhR7F_3w/exec"
    private val NUMERO_SOPORTE_WSP = "51916224843"
    private val URL_POLITICA_PRIVACIDAD = "https://sites.google.com/view/yapealdia/documentaci%C3%B3n"
    private val URL_TUTORIAL_QR = "https://sites.google.com/view/yapealdia/inicio"

    private val REQ_GOOGLE_PICKER_REGISTRO = 1001
    private val REQ_GOOGLE_PICKER_LOGIN = 1002
    private val REQ_SELECCIONAR_IMAGEN_QR_YAPE = 1005
    private val REQ_SELECCIONAR_IMAGEN_QR_PLIN = 1006

    private val COLOR_PRIMARY = "#6B1D7B"
    private val COLOR_ACCENT = "#00D2B4"

    private val client = OkHttpClient()
    private var motorVozCajero: TextToSpeech? = null
    private var vozLista = false

    private lateinit var bannerSinInternet: TextView
    private lateinit var rootLayout: FrameLayout

    // SECCIONES
    private lateinit var layoutPortada: LinearLayout
    private lateinit var layoutRegistroDueño: LinearLayout
    private lateinit var layoutLoginDueño: LinearLayout
    private lateinit var layoutLoginCajero: LinearLayout
    private lateinit var layoutBienvenida: LinearLayout
    private lateinit var layoutPermiso1Lector: LinearLayout
    private lateinit var layoutPermiso2Alertas: LinearLayout
    private lateinit var layoutPermiso3Bateria: LinearLayout

    // DASHBOARD PRINCIPAL
    private lateinit var layoutAppPrincipal: RelativeLayout
    private lateinit var scrollPrincipal: ScrollView
    private lateinit var tabCajaPOS: LinearLayout
    private lateinit var tabCajeros: LinearLayout
    private lateinit var tabConfiguracion: LinearLayout
    private lateinit var barraNavegacionInferior: LinearLayout
    private lateinit var btnNavCaja: Button
    private lateinit var btnNavCajeros: Button
    private lateinit var btnNavConfig: Button

    // POS & CAJA
    private lateinit var txtInfoCajero: TextView
    private lateinit var imgQrPOS: ImageView
    private lateinit var txtMontoQrPOS: TextView
    private lateinit var switchVozCaja: Switch
    private lateinit var btnModoFraseMotivadora: Button
    private lateinit var btnModoFraseBarrio: Button
    private lateinit var btnModoFraseDirecto: Button
    private lateinit var txtTotalHoyCaja: TextView
    private lateinit var txtDesgloseYapePlin: TextView
    private lateinit var barraProgresoYapeSegment: View
    private lateinit var barraProgresoPlinSegment: View
    private lateinit var txtEstadoReceptorDueno: TextView
    private lateinit var inBuscarCobroCaja: EditText
    private lateinit var btnOcultarSaldo: Button
    private lateinit var layoutListaCobrosCaja: LinearLayout
    private var ultimoIdCobroConocido = -1
    private var jobSincronizador: Job? = null

    // TURNOS & AUDITORÍA
    private var timestampInicioTurnoCajero: Long = 0L
    private var fechaInicioTurnoStr = ""
    private var horaInicioTurnoStr = ""
    private var saldoOculto = false
    private var totalVentasFiltradas = 0.0
    private var totalYapeFiltrado = 0.0
    private var totalPlinFiltrado = 0.0
    private var cantidadVentasFiltradas = 0
    private var ultimoArrayCobrosCache = JSONArray()
    private var fechaSeleccionadaFiltro = ""
    private var esModoOscuro = false
    private var esLetraGrande = false

    // CANDADOS ANTI-DOBLE CLIC (EVITA CREAR 2 VECES EL MISMO NEGOCIO O CAJERO)
    private var procesandoRegistroTienda = false
    private var codigoPendienteRegistro = ""
    private var claveIntentoRegistro = ""
    private var procesandoLoginDueno = false
    private var procesandoLoginCajero = false
    private var procesandoCrearCajero = false

    // DIAGNÓSTICO Y CONFIG
    private lateinit var badgeLectorStatus: TextView
    private lateinit var badgeBateriaStatus: TextView
    private lateinit var badgeNotifStatus: TextView
    private lateinit var badgeMarcaStatus: TextView
    private lateinit var txtBannerCodigoCajeros: TextView
    private lateinit var btnToggleVerCodigoTienda: Button
    private var codigoTiendaOculto = true
    private lateinit var inCorreoRegistro: EditText
    private lateinit var inCorreoLoginDueño: EditText
    private lateinit var layoutListaCajerosAdmin: LinearLayout
    private lateinit var btnModoOscuroAjustes: Button
    private lateinit var btnLetraGrandeAjustes: Button

    // QR DE YAPE Y PLIN EN SIMULTÁNEO
    private var qrTemporalYapeDetectado: String = ""
    private var qrTemporalYapeImgBase64: String = ""
    private var qrTemporalPlinDetectado: String = ""
    private var qrTemporalPlinImgBase64: String = ""
    private var qrMostradorActivoTipo: String = "" // "YAPE", "PLIN" o ""
    private lateinit var btnMostrarQrYapePOS: Button
    private lateinit var btnMostrarQrPlinPOS: Button
    private lateinit var layoutContenedorQR: LinearLayout
    private lateinit var layoutAccionAdjuntarQr: LinearLayout
    private lateinit var layoutEstadoQrGuardado: LinearLayout
    private lateinit var txtEstadoQrGuardado: TextView
    private lateinit var txtPreviaQrDetectado: TextView
    private lateinit var btnGuardarQrDeYape: Button
    private lateinit var txtPreviaQrPlinDetectado: TextView
    private lateinit var btnGuardarQrDePlin: Button

    // FILTRO CALENDARIO (DECLARADOS CORRECTAMENTE)
    private lateinit var cardFiltroFechas: LinearLayout
    private lateinit var txtTituloPeriodo: TextView
    private lateinit var btnFiltroHoy: Button
    private lateinit var btnFiltroAyer: Button
    private lateinit var btnFiltroCalendario: Button

    private var esSesionDueño = false

    override fun attachBaseContext(newBase: Context) {
        val prefs = newBase.getSharedPreferences("YapePrefs", Context.MODE_PRIVATE)
        val letraGrande = prefs.getBoolean("modo_letra_grande", false)
        val config = Configuration(newBase.resources.configuration)
        config.fontScale = if (letraGrande) 1.35f else 1.0f
        val ctxEscalado = newBase.createConfigurationContext(config)
        super.attachBaseContext(ctxEscalado)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val prefs = getSharedPreferences("YapePrefs", Context.MODE_PRIVATE)
        esModoOscuro = prefs.getBoolean("modo_oscuro", false)
        esLetraGrande = prefs.getBoolean("modo_letra_grande", false)

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            if (checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED) {
                requestPermissions(arrayOf(Manifest.permission.POST_NOTIFICATIONS), 101)
            }
        }

        try {
            motorVozCajero = TextToSpeech(this, this, "com.google.android.tts")
        } catch (e: Exception) {
            motorVozCajero = TextToSpeech(this, this)
        }

        rootLayout = FrameLayout(this).apply {
            setBackgroundColor(Color.parseColor(if (esModoOscuro) "#0B0F19" else "#F8FAFC"))
            fitsSystemWindows = true
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
                setOnApplyWindowInsetsListener { view, insets ->
                    val sysBars = insets.getInsets(android.view.WindowInsets.Type.systemBars())
                    view.setPadding(sysBars.left, sysBars.top, sysBars.right, sysBars.bottom)
                    insets
                }
            }
        }

        bannerSinInternet = TextView(this).apply {
            text = "⚠️ Modo Sin Conexión • Reconectando..."
            textSize = 12f
            setTypeface(Typeface.create("sans-serif-medium", Typeface.BOLD))
            setTextColor(Color.parseColor(if (esModoOscuro) "#FDE68A" else "#92400E"))
            setBackgroundColor(Color.parseColor(if (esModoOscuro) "#78350F" else "#FEF3C7"))
            gravity = Gravity.CENTER
            setPadding(dp(16), dp(10), dp(16), dp(10))
            visibility = View.GONE
        }

        val scrollOnboarding = ScrollView(this)
        val containerOnboarding = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(16), dp(20), dp(16), dp(28))
        }
        scrollOnboarding.addView(containerOnboarding)

        fun ocultarTecladoOnboarding() {
            try {
                val imm = getSystemService(Context.INPUT_METHOD_SERVICE) as InputMethodManager
                val foco = currentFocus
                if (foco != null) imm.hideSoftInputFromWindow(foco.windowToken, 0)
            } catch (_: Exception) {}
        }

        fun crearCampoPinConOjito(
            hintText: String,
            maxDigitos: Int = 4,
            imeAction: Int = EditorInfo.IME_ACTION_DONE
        ): Pair<LinearLayout, EditText> {
            val contenedor = LinearLayout(this).apply {
                orientation = LinearLayout.HORIZONTAL
                gravity = Gravity.CENTER_VERTICAL
                background = crearBordeRedondo(
                    if (esModoOscuro) "#0F172A" else "#F8FAFC",
                    if (esModoOscuro) "#334155" else "#CBD5E1",
                    14f
                )
                setPadding(dp(14), dp(2), dp(6), dp(2))
                layoutParams = LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.MATCH_PARENT,
                    LinearLayout.LayoutParams.WRAP_CONTENT
                ).apply { setMargins(0, 0, 0, dp(10)) }
            }
            var pinVisible = false
            val input = EditText(this).apply {
                hint = hintText
                textSize = 15f
                isSingleLine = true
                maxLines = 1
                imeOptions = imeAction
                inputType = android.text.InputType.TYPE_CLASS_NUMBER or android.text.InputType.TYPE_NUMBER_VARIATION_PASSWORD
                if (maxDigitos > 0) {
                    filters = arrayOf(android.text.InputFilter.LengthFilter(maxDigitos))
                }
                setBackgroundColor(Color.TRANSPARENT)
                setTextColor(Color.parseColor(if (esModoOscuro) "#F8FAFC" else "#0F172A"))
                setHintTextColor(Color.parseColor(if (esModoOscuro) "#64748B" else "#94A3B8"))
                setPadding(0, dp(12), dp(8), dp(12))
                layoutParams = LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f)
            }
            val btnVerPin = TextView(this).apply {
                text = "👁️"
                textSize = 16f
                gravity = Gravity.CENTER
                contentDescription = "Mostrar u ocultar PIN"
                layoutParams = LinearLayout.LayoutParams(dp(42), dp(42))
                aplicarEfectoPresion(this)
                setOnClickListener {
                    pinVisible = !pinVisible
                    val cursor = input.selectionEnd.coerceAtLeast(0)
                    input.inputType = if (pinVisible) {
                        android.text.InputType.TYPE_CLASS_NUMBER
                    } else {
                        android.text.InputType.TYPE_CLASS_NUMBER or android.text.InputType.TYPE_NUMBER_VARIATION_PASSWORD
                    }
                    text = if (pinVisible) "🙈" else "👁️"
                    input.setSelection(cursor.coerceAtMost(input.text?.length ?: 0))
                }
            }
            contenedor.addView(input)
            contenedor.addView(btnVerPin)
            return Pair(contenedor, input)
        }

        fun crearTabsAccesoDueno(activoRegistro: Boolean, alCambiar: (irARegistro: Boolean) -> Unit): LinearLayout {
            val barra = LinearLayout(this).apply {
                orientation = LinearLayout.HORIZONTAL
                weightSum = 2f
                background = crearBordeRedondo(
                    if (esModoOscuro) "#0F172A" else "#F1F5F9",
                    if (esModoOscuro) "#334155" else "#E2E8F0",
                    14f
                )
                setPadding(dp(4), dp(4), dp(4), dp(4))
                layoutParams = LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.MATCH_PARENT,
                    LinearLayout.LayoutParams.WRAP_CONTENT
                ).apply { setMargins(0, 0, 0, dp(14)) }
            }
            val tabLogin = TextView(this).apply {
                text = "Iniciar Sesión"
                textSize = 13.5f
                gravity = Gravity.CENTER
                setTypeface(null, Typeface.BOLD)
                setPadding(dp(8), dp(10), dp(8), dp(10))
                layoutParams = LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f)
                if (!activoRegistro) {
                    background = crearDegradadoRedondo("#7A2491", "#561666", "#561666", 11f, 0f)
                    setTextColor(Color.WHITE)
                    elevation = dpF(2f)
                } else {
                    setBackgroundColor(Color.TRANSPARENT)
                    setTextColor(Color.parseColor(if (esModoOscuro) "#94A3B8" else "#64748B"))
                }
                aplicarEfectoPresion(this)
                setOnClickListener { if (activoRegistro) alCambiar(false) }
            }
            val tabReg = TextView(this).apply {
                text = "Crear Cuenta"
                textSize = 13.5f
                gravity = Gravity.CENTER
                setTypeface(null, Typeface.BOLD)
                setPadding(dp(8), dp(10), dp(8), dp(10))
                layoutParams = LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f)
                if (activoRegistro) {
                    background = crearDegradadoRedondo("#7A2491", "#561666", "#561666", 11f, 0f)
                    setTextColor(Color.WHITE)
                    elevation = dpF(2f)
                } else {
                    setBackgroundColor(Color.TRANSPARENT)
                    setTextColor(Color.parseColor(if (esModoOscuro) "#94A3B8" else "#64748B"))
                }
                aplicarEfectoPresion(this)
                setOnClickListener { if (!activoRegistro) alCambiar(true) }
            }
            barra.addView(tabLogin)
            barra.addView(tabReg)
            return barra
        }

        // 1. PORTADA (Entrada directa sin diálogos intermedios)
        layoutPortada = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL }
        val cardPortada = crearTarjetaFintech(this)
        val imgBanner = ImageView(this).apply {
            setImageResource(R.drawable.logo_horizontal)
            adjustViewBounds = true
            scaleType = ImageView.ScaleType.FIT_CENTER
            layoutParams = LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT).apply {
                setMargins(0, dp(6), 0, dp(10))
            }
        }
        val txtSubtituloPortada = TextView(this).apply {
            text = "Anuncia tus cobros de Yape y Plin al instante por voz y lleva el control de tu caja."
            textSize = 13.5f
            gravity = Gravity.CENTER
            setTextColor(Color.parseColor(if (esModoOscuro) "#CBD5E1" else "#475569"))
            setPadding(dp(8), 0, dp(8), dp(16))
        }
        val tiendaGuardada = prefs.getBoolean("tienda_registrada", false)
        val nombreGuardado = prefs.getString("nombre_tienda", "") ?: ""
        val txtNegocioGuardado = if (tiendaGuardada && nombreGuardado.isNotEmpty()) {
            TextView(this).apply {
                text = "✓ Negocio activo en este celular: $nombreGuardado"
                textSize = 12.5f
                gravity = Gravity.CENTER
                setTypeface(null, Typeface.BOLD)
                setTextColor(Color.parseColor(if (esModoOscuro) "#6EE7B7" else "#047857"))
                background = crearBordeRedondo(
                    if (esModoOscuro) "#064E3B" else "#ECFDF5",
                    if (esModoOscuro) "#059669" else "#A7F3D0",
                    12f
                )
                setPadding(dp(12), dp(8), dp(12), dp(8))
                layoutParams = LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.MATCH_PARENT,
                    LinearLayout.LayoutParams.WRAP_CONTENT
                ).apply { setMargins(0, 0, 0, dp(12)) }
            }
        } else null

        val btnDueño = crearBotonPrimario(this, if (tiendaGuardada) "👑 Entrar a mi Negocio" else "👑 Ya tengo cuenta (Dueño)") {
            ocultarTecladoOnboarding()
            if (prefs.getBoolean("tienda_registrada", false)) {
                pedirPinDueño(prefs) {
                    esSesionDueño = true
                    prefs.edit()
                        .putBoolean("es_celular_dueño_receptor", true)
                        .putBoolean("cajero_logueado", false)
                        .apply()
                    verificarAsistentePermisosOEntrar()
                }
            } else {
                mostrarSeccion(layoutLoginDueño)
            }
        }
        val btnCrearNegocioPortada = crearBotonSecundario(this, "✨ Crear Negocio Nuevo (Gratis)") {
            ocultarTecladoOnboarding()
            mostrarSeccion(layoutRegistroDueño)
        }
        val txtSeparadorCajero = TextView(this).apply {
            text = "¿Atiendes en caja o sucursal?"
            textSize = 12f
            gravity = Gravity.CENTER
            setTextColor(Color.parseColor(if (esModoOscuro) "#94A3B8" else "#64748B"))
            setPadding(0, dp(10), 0, dp(4))
        }
        val btnCajero = crearBotonSecundario(this, "🛒 Soy Cajero (Entrar a Caja)") {
            ocultarTecladoOnboarding()
            mostrarSeccion(layoutLoginCajero)
        }
        val txtAvisoLegalPortada = TextView(this).apply {
            text = "ℹ️ NotiAlDía: Voz para Yape y Plin es una herramienta independiente de anuncio por voz y control de caja para comercios. No somos una entidad bancaria, no retenemos dinero y no tenemos afiliación oficial con BCP (Yape) ni Interbank/BBVA/Scotiabank (Plin)."
            textSize = 11f
            setTextColor(Color.parseColor(if (esModoOscuro) "#94A3B8" else "#64748B"))
            gravity = Gravity.CENTER
            setPadding(dp(8), dp(14), dp(8), dp(4))
        }
        val btnPoliticaPortada = Button(this).apply {
            text = "📄 Política de Privacidad y Seguridad de Datos"
            setTextColor(Color.parseColor(if (esModoOscuro) "#60A5FA" else "#2563EB"))
            setBackgroundColor(Color.TRANSPARENT)
            textSize = 12f
            isAllCaps = false
            setOnClickListener { startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(URL_POLITICA_PRIVACIDAD))) }
        }
        cardPortada.addView(imgBanner)
        cardPortada.addView(txtSubtituloPortada)
        if (txtNegocioGuardado != null) cardPortada.addView(txtNegocioGuardado)
        cardPortada.addView(btnDueño)
        cardPortada.addView(btnCrearNegocioPortada)
        cardPortada.addView(txtSeparadorCajero)
        cardPortada.addView(btnCajero)
        cardPortada.addView(txtAvisoLegalPortada)
        cardPortada.addView(btnPoliticaPortada)
        layoutPortada.addView(cardPortada)

        // 2. REGISTRO DUEÑO (Con pestañas rápidas + ojito PIN + navegación fluida)
        layoutRegistroDueño = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL; visibility = View.GONE }
        val cardReg = crearTarjetaFintech(this)
        val tabsReg = crearTabsAccesoDueno(activoRegistro = true) { irARegistro ->
            if (!irARegistro) {
                ocultarTecladoOnboarding()
                val corEscrito = inCorreoRegistro.text.toString().trim()
                if (corEscrito.isNotEmpty() && inCorreoLoginDueño.text.toString().trim().isEmpty()) {
                    inCorreoLoginDueño.setText(corEscrito)
                }
                mostrarSeccion(layoutLoginDueño)
            }
        }
        val txtTitReg = TextView(this).apply {
            text = "Crea tu negocio en segundos"
            textSize = 20f
            setTypeface(null, Typeface.BOLD)
            setTextColor(Color.parseColor(if (esModoOscuro) "#E9D5FF" else COLOR_PRIMARY))
        }
        val txtSubReg = TextView(this).apply {
            text = "Solo necesitas el nombre de tu negocio, tu Gmail y un PIN de 4 dígitos."
            textSize = 12.5f
            setTextColor(Color.parseColor(if (esModoOscuro) "#94A3B8" else "#64748B"))
            setPadding(0, dp(2), 0, dp(12))
        }
        val inNom = crearInputFintech(this, "Nombre de tu negocio (Ej: Bodega Sol)").apply {
            isSingleLine = true
            maxLines = 1
            imeOptions = EditorInfo.IME_ACTION_NEXT
        }
        inCorreoRegistro = crearInputFintech(this, "Tu correo Gmail").apply {
            isSingleLine = true
            maxLines = 1
            inputType = android.text.InputType.TYPE_CLASS_TEXT or android.text.InputType.TYPE_TEXT_VARIATION_EMAIL_ADDRESS
            imeOptions = EditorInfo.IME_ACTION_NEXT
        }
        val btnGoogleReg = crearBotonSecundario(this, "G  Usar mi correo Gmail del celular") {
            try {
                val intent = AccountManager.newChooseAccountIntent(null, null, arrayOf("com.google"), null, null, null, null)
                startActivityForResult(intent, REQ_GOOGLE_PICKER_REGISTRO)
            } catch (e: Exception) {
                Toast.makeText(this, "Escribe tu correo manualmente arriba", Toast.LENGTH_SHORT).show()
            }
        }
        val (wrapP1, inP1) = crearCampoPinConOjito("Crea tu PIN (4 dígitos)", 4, EditorInfo.IME_ACTION_NEXT)
        val (wrapP2, inP2) = crearCampoPinConOjito("Repite tu PIN (4 dígitos)", 4, EditorInfo.IME_ACTION_DONE)
        lateinit var btnCrear: Button
        inP2.setOnEditorActionListener { _, actionId, event ->
            if (actionId == EditorInfo.IME_ACTION_DONE ||
                (event != null && event.keyCode == KeyEvent.KEYCODE_ENTER && event.action == KeyEvent.ACTION_DOWN)
            ) {
                btnCrear.performClick()
                true
            } else false
        }
        btnCrear = crearBotonPrimario(this, "Crear mi Negocio 🚀") {
            ocultarTecladoOnboarding()
            if (procesandoRegistroTienda) {
                Toast.makeText(this, "⏳ Ya estamos creando tu negocio, espera un momento...", Toast.LENGTH_SHORT).show()
                return@crearBotonPrimario
            }
            val nom = inNom.text.toString().trim()
            val cor = inCorreoRegistro.text.toString().trim()
            val p1 = inP1.text.toString().trim()
            val p2 = inP2.text.toString().trim()
            when {
                nom.isEmpty() -> {
                    Toast.makeText(this, "Escribe el nombre de tu negocio", Toast.LENGTH_SHORT).show()
                    inNom.requestFocus()
                    return@crearBotonPrimario
                }
                cor.isEmpty() || !cor.contains("@") -> {
                    Toast.makeText(this, "Ingresa o elige un correo Gmail válido", Toast.LENGTH_SHORT).show()
                    inCorreoRegistro.requestFocus()
                    return@crearBotonPrimario
                }
                p1.length < 4 -> {
                    Toast.makeText(this, "Tu PIN debe tener exactamente 4 dígitos", Toast.LENGTH_SHORT).show()
                    inP1.requestFocus()
                    return@crearBotonPrimario
                }
                p1 != p2 -> {
                    Toast.makeText(this, "Los dos PIN no coinciden. Revisa con el ícono 👁️", Toast.LENGTH_SHORT).show()
                    inP2.requestFocus()
                    return@crearBotonPrimario
                }
            }

            // Candado Anti-Doble Clic inmediato + reutilización de código si es el mismo intento
            procesandoRegistroTienda = true
            btnCrear.isEnabled = false
            btnCrear.text = "⏳ Creando tu negocio, espera..."

            val claveActual = "${nom.lowercase(Locale.ROOT)}|${cor.lowercase(Locale.ROOT)}"
            if (claveActual != claveIntentoRegistro || codigoPendienteRegistro.isEmpty()) {
                claveIntentoRegistro = claveActual
                codigoPendienteRegistro = nom.replace(" ", "").take(5).uppercase(Locale.ROOT) + "-" + (100..999).random()
            }
            val cod = codigoPendienteRegistro

            CoroutineScope(Dispatchers.IO).launch {
                try {
                    val json = JSONObject().apply {
                        put("accion", "registrar_tienda")
                        put("codigoTienda", cod)
                        put("nombreNegocio", nom)
                        put("correo", cor)
                        put("pinDueño", p1)
                        put("qrBase", "")
                    }
                    val body = json.toString().toRequestBody("application/json; charset=utf-8".toMediaType())
                    val req = Request.Builder().url(SERVIDOR_URL).post(body).build()
                    val res = client.newCall(req).execute()
                    val resJson = JSONObject(res.body?.string() ?: "")
                    res.close()
                    if (resJson.optString("status") == "exito") {
                        val topic = "tienda_" + cod.replace(Regex("[^a-zA-Z0-9-_.~%]"), "_")
                        FirebaseMessaging.getInstance().subscribeToTopic(topic)
                        prefs.edit().putString("nombre_tienda", nom).putString("correo_tienda", cor)
                            .putString("codigo_tienda", cod).putString("pin_dueño", p1)
                            .putString("sheet_url_cliente", resJson.optString("sheetUrl", ""))
                            .putBoolean("tienda_registrada", true)
                            .putBoolean("es_celular_dueño_receptor", true)
                            .putBoolean("cajero_logueado", false)
                            .apply()
                        runOnUiThread {
                            procesandoRegistroTienda = false
                            btnCrear.isEnabled = true
                            btnCrear.text = "Crear mi Negocio 🚀"
                            esSesionDueño = true
                            mostrarSeccion(layoutBienvenida)
                        }
                    } else {
                        runOnUiThread {
                            procesandoRegistroTienda = false
                            btnCrear.isEnabled = true
                            btnCrear.text = "Crear mi Negocio 🚀"
                            AlertDialog.Builder(this@MainActivity).setTitle("Aviso").setMessage(resJson.optString("mensaje"))
                                .setPositiveButton("Iniciar Sesión") { _, _ ->
                                    inCorreoLoginDueño.setText(cor)
                                    mostrarSeccion(layoutLoginDueño)
                                }.setNegativeButton("Cerrar", null).show()
                        }
                    }
                } catch (e: Exception) {
                    runOnUiThread {
                        procesandoRegistroTienda = false
                        btnCrear.isEnabled = true
                        btnCrear.text = "Crear mi Negocio 🚀"
                        Toast.makeText(this@MainActivity, "Error de conexión. Intenta nuevamente.", Toast.LENGTH_SHORT).show()
                    }
                }
            }
        }
        val btnRegresarReg = TextView(this).apply {
            text = "← Regresar al inicio"
            textSize = 14f
            gravity = Gravity.CENTER
            setTypeface(Typeface.create("sans-serif-medium", Typeface.BOLD))
            setTextColor(Color.parseColor(if (esModoOscuro) "#60A5FA" else "#2563EB"))
            minHeight = dp(44)
            setPadding(dp(8), dp(10), dp(8), dp(4))
            aplicarEfectoPresion(this)
            setOnClickListener {
                ocultarTecladoOnboarding()
                mostrarSeccion(layoutPortada)
            }
        }
        cardReg.addView(tabsReg)
        cardReg.addView(txtTitReg)
        cardReg.addView(txtSubReg)
        cardReg.addView(inNom)
        cardReg.addView(btnGoogleReg)
        cardReg.addView(inCorreoRegistro)
        cardReg.addView(wrapP1)
        cardReg.addView(wrapP2)
        cardReg.addView(btnCrear)
        cardReg.addView(btnRegresarReg)
        layoutRegistroDueño.addView(cardReg)

        // 3. LOGIN DUEÑO (Con pestañas rápidas + ojito PIN + recuperación con aviso claro)
        layoutLoginDueño = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL; visibility = View.GONE }
        val cardLogD = crearTarjetaFintech(this)
        val tabsLogD = crearTabsAccesoDueno(activoRegistro = false) { irARegistro ->
            if (irARegistro) {
                ocultarTecladoOnboarding()
                val corEscrito = inCorreoLoginDueño.text.toString().trim()
                if (corEscrito.isNotEmpty() && inCorreoRegistro.text.toString().trim().isEmpty()) {
                    inCorreoRegistro.setText(corEscrito)
                }
                mostrarSeccion(layoutRegistroDueño)
            }
        }
        val txtTitLogD = TextView(this).apply {
            text = "Bienvenido de vuelta"
            textSize = 20f
            setTypeface(null, Typeface.BOLD)
            setTextColor(Color.parseColor(if (esModoOscuro) "#E9D5FF" else COLOR_PRIMARY))
        }
        val txtSubLogD = TextView(this).apply {
            text = "Ingresa con tu correo Gmail y tu PIN de 4 dígitos."
            textSize = 12.5f
            setTextColor(Color.parseColor(if (esModoOscuro) "#94A3B8" else "#64748B"))
            setPadding(0, dp(2), 0, dp(12))
        }
        inCorreoLoginDueño = crearInputFintech(this, "Tu correo Gmail").apply {
            isSingleLine = true
            maxLines = 1
            inputType = android.text.InputType.TYPE_CLASS_TEXT or android.text.InputType.TYPE_TEXT_VARIATION_EMAIL_ADDRESS
            imeOptions = EditorInfo.IME_ACTION_NEXT
        }
        val btnGoogleLogin = crearBotonSecundario(this, "G  Usar mi correo Gmail del celular") {
            try {
                val intent = AccountManager.newChooseAccountIntent(null, null, arrayOf("com.google"), null, null, null, null)
                startActivityForResult(intent, REQ_GOOGLE_PICKER_LOGIN)
            } catch (e: Exception) {
                Toast.makeText(this, "Escribe tu correo manualmente arriba", Toast.LENGTH_SHORT).show()
            }
        }
        val (wrapPinLogD, inPinLogD) = crearCampoPinConOjito("Tu PIN (4 dígitos)", 4, EditorInfo.IME_ACTION_DONE)
        lateinit var btnEntrarDueño: Button
        inPinLogD.setOnEditorActionListener { _, actionId, event ->
            if (actionId == EditorInfo.IME_ACTION_DONE ||
                (event != null && event.keyCode == KeyEvent.KEYCODE_ENTER && event.action == KeyEvent.ACTION_DOWN)
            ) {
                btnEntrarDueño.performClick()
                true
            } else false
        }
        btnEntrarDueño = crearBotonPrimario(this, "Ingresar a mi Negocio 🚀") {
            ocultarTecladoOnboarding()
            if (procesandoLoginDueno) return@crearBotonPrimario
            val cor = inCorreoLoginDueño.text.toString().trim()
            val pin = inPinLogD.text.toString().trim()
            when {
                cor.isEmpty() -> {
                    Toast.makeText(this, "Ingresa o selecciona tu correo Gmail", Toast.LENGTH_SHORT).show()
                    inCorreoLoginDueño.requestFocus()
                    return@crearBotonPrimario
                }
                pin.isEmpty() -> {
                    Toast.makeText(this, "Ingresa tu PIN de 4 dígitos", Toast.LENGTH_SHORT).show()
                    inPinLogD.requestFocus()
                    return@crearBotonPrimario
                }
            }
            procesandoLoginDueno = true
            btnEntrarDueño.isEnabled = false
            btnEntrarDueño.text = "⏳ Verificando cuenta..."
            CoroutineScope(Dispatchers.IO).launch {
                try {
                    val json = JSONObject().apply {
                        put("accion", "login_dueño")
                        put("correo", cor)
                        put("pinDueño", pin)
                    }
                    val body = json.toString().toRequestBody("application/json; charset=utf-8".toMediaType())
                    val req = Request.Builder().url(SERVIDOR_URL).post(body).build()
                    val res = client.newCall(req).execute()
                    val resJson = JSONObject(res.body?.string() ?: "")
                    res.close()
                    if (resJson.optString("status") == "exito") {
                        val cod = resJson.getString("codigoTienda")
                        val nom = resJson.getString("nombreNegocio")
                        val topic = "tienda_" + cod.replace(Regex("[^a-zA-Z0-9-_.~%]"), "_")
                        FirebaseMessaging.getInstance().subscribeToTopic(topic)
                        val qrRemotoRaw = resJson.optString("qrBase", "")
                        val partesQr = qrRemotoRaw.split("|||")
                        val qrYapeRemoto = partesQr.getOrNull(0) ?: ""
                        val qrPlinRemoto = partesQr.getOrNull(1) ?: ""
                        val editor = prefs.edit().putString("codigo_tienda", cod).putString("nombre_tienda", nom)
                            .putString("correo_tienda", cor).putString("pin_dueño", pin)
                            .putString("sheet_url_cliente", resJson.optString("sheetUrl", ""))
                            .putString("lista_cajeros", resJson.optString("cajeros", "[]"))
                            .putBoolean("tienda_registrada", true)
                            .putBoolean("es_celular_dueño_receptor", true)
                            .putBoolean("cajero_logueado", false)
                        if (qrYapeRemoto.isNotEmpty()) editor.putString("qr_base_yape", qrYapeRemoto)
                        if (qrPlinRemoto.isNotEmpty()) editor.putString("qr_base_plin", qrPlinRemoto)
                        editor.commit()
                        runOnUiThread {
                            procesandoLoginDueno = false
                            btnEntrarDueño.isEnabled = true
                            btnEntrarDueño.text = "Ingresar a mi Negocio 🚀"
                            esSesionDueño = true
                            verificarAsistentePermisosOEntrar()
                        }
                    } else {
                        runOnUiThread {
                            procesandoLoginDueno = false
                            btnEntrarDueño.isEnabled = true
                            btnEntrarDueño.text = "Ingresar a mi Negocio 🚀"
                            Toast.makeText(this@MainActivity, resJson.optString("mensaje"), Toast.LENGTH_SHORT).show()
                        }
                    }
                } catch (e: Exception) {
                    runOnUiThread {
                        procesandoLoginDueno = false
                        btnEntrarDueño.isEnabled = true
                        btnEntrarDueño.text = "Ingresar a mi Negocio 🚀"
                        Toast.makeText(this@MainActivity, "Error de conexión. Intenta de nuevo.", Toast.LENGTH_SHORT).show()
                    }
                }
            }
        }
        val btnOlvido = TextView(this).apply {
            text = "¿Olvidaste tu PIN? Recupéralo por correo"
            textSize = 13.5f
            gravity = Gravity.CENTER
            setTextColor(Color.parseColor(if (esModoOscuro) "#60A5FA" else "#2563EB"))
            minHeight = dp(40)
            setPadding(dp(8), dp(10), dp(8), dp(2))
            aplicarEfectoPresion(this)
            setOnClickListener {
                val cor = inCorreoLoginDueño.text.toString().trim()
                if (cor.isEmpty() || !cor.contains("@")) {
                    Toast.makeText(this@MainActivity, "Escribe primero tu correo Gmail para enviarte tu PIN", Toast.LENGTH_SHORT).show()
                    inCorreoLoginDueño.requestFocus()
                } else {
                    ocultarTecladoOnboarding()
                    solicitarRecuperacionPinPorCorreo(cor)
                }
            }
        }
        val btnRegresarLogD = TextView(this).apply {
            text = "← Regresar al inicio"
            textSize = 14f
            gravity = Gravity.CENTER
            setTypeface(Typeface.create("sans-serif-medium", Typeface.BOLD))
            setTextColor(Color.parseColor(if (esModoOscuro) "#60A5FA" else "#2563EB"))
            minHeight = dp(44)
            setPadding(dp(8), dp(6), dp(8), dp(4))
            aplicarEfectoPresion(this)
            setOnClickListener {
                ocultarTecladoOnboarding()
                mostrarSeccion(layoutPortada)
            }
        }
        cardLogD.addView(tabsLogD)
        cardLogD.addView(txtTitLogD)
        cardLogD.addView(txtSubLogD)
        cardLogD.addView(btnGoogleLogin)
        cardLogD.addView(inCorreoLoginDueño)
        cardLogD.addView(wrapPinLogD)
        cardLogD.addView(btnEntrarDueño)
        cardLogD.addView(btnOlvido)
        cardLogD.addView(btnRegresarLogD)
        layoutLoginDueño.addView(cardLogD)

        // 4. LOGIN CAJERO (Con ojito PIN + navegación fluida + enlace regresar)
        layoutLoginCajero = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL; visibility = View.GONE }
        val cardLogC = crearTarjetaFintech(this)
        val txtTitLogC = TextView(this).apply {
            text = "Acceso para Cajeros 🛒"
            textSize = 21f
            setTypeface(null, Typeface.BOLD)
            setTextColor(Color.parseColor(if (esModoOscuro) "#E9D5FF" else COLOR_PRIMARY))
        }
        val txtSubLogC = TextView(this).apply {
            text = "Pide al dueño el código de tienda, tu nombre y tu PIN."
            textSize = 12.5f
            setTextColor(Color.parseColor(if (esModoOscuro) "#94A3B8" else "#64748B"))
            setPadding(0, dp(2), 0, dp(12))
        }
        val inCodC = crearInputFintech(this, "Código de Tienda (Ej: BODEG-123)").apply {
            setText(prefs.getString("codigo_tienda", ""))
            isSingleLine = true
            maxLines = 1
            imeOptions = EditorInfo.IME_ACTION_NEXT
        }
        val inNomC = crearInputFintech(this, "Tu Nombre (Ej: Carlos)").apply {
            isSingleLine = true
            maxLines = 1
            imeOptions = EditorInfo.IME_ACTION_NEXT
        }
        val (wrapPinC, inPinC) = crearCampoPinConOjito("Tu PIN de cajero", 0, EditorInfo.IME_ACTION_DONE)
        lateinit var btnEntrarCaja: Button
        inPinC.setOnEditorActionListener { _, actionId, event ->
            if (actionId == EditorInfo.IME_ACTION_DONE ||
                (event != null && event.keyCode == KeyEvent.KEYCODE_ENTER && event.action == KeyEvent.ACTION_DOWN)
            ) {
                btnEntrarCaja.performClick()
                true
            } else false
        }
        btnEntrarCaja = crearBotonPrimario(this, "Iniciar Turno de Caja 🚀") {
            ocultarTecladoOnboarding()
            if (procesandoLoginCajero) {
                Toast.makeText(this, "⏳ Conectando con la caja, espera un momento...", Toast.LENGTH_SHORT).show()
                return@crearBotonPrimario
            }
            val cod = inCodC.text.toString().trim()
            val caj = inNomC.text.toString().trim()
            val pin = inPinC.text.toString().trim()
            when {
                cod.isEmpty() -> {
                    Toast.makeText(this, "Ingresa el código de tienda", Toast.LENGTH_SHORT).show()
                    inCodC.requestFocus()
                    return@crearBotonPrimario
                }
                caj.isEmpty() -> {
                    Toast.makeText(this, "Ingresa tu nombre de cajero", Toast.LENGTH_SHORT).show()
                    inNomC.requestFocus()
                    return@crearBotonPrimario
                }
                pin.isEmpty() -> {
                    Toast.makeText(this, "Ingresa tu PIN de cajero", Toast.LENGTH_SHORT).show()
                    inPinC.requestFocus()
                    return@crearBotonPrimario
                }
            }
            ejecutarLoginCajeroConControlDeSesion(prefs, cod, caj, pin, forzarTraslado = false)
        }
        val txtAvisoPrivacidadCajero = TextView(this).apply {
            text = "🔒 Privacidad para el Cajero: NotiAlDía NO lee el Yape personal de tu celular. Tu equipo solo recibe las alertas de cobros de la tienda."
            textSize = 12f
            setTextColor(Color.parseColor(if (esModoOscuro) "#94A3B8" else "#475569"))
            setPadding(dp(4), dp(12), dp(4), dp(4))
        }
        val btnRegresarLoginCajero = TextView(this).apply {
            text = "← Regresar al inicio de sesión"
            textSize = 14f
            gravity = Gravity.CENTER
            setTypeface(Typeface.create("sans-serif-medium", Typeface.BOLD))
            setTextColor(Color.parseColor(if (esModoOscuro) "#60A5FA" else "#2563EB"))
            minHeight = dp(44)
            setPadding(dp(8), dp(12), dp(8), dp(4))
            aplicarEfectoPresion(this)
            setOnClickListener {
                ocultarTecladoOnboarding()
                mostrarSeccion(layoutPortada)
            }
        }
        cardLogC.addView(txtTitLogC)
        cardLogC.addView(txtSubLogC)
        cardLogC.addView(inCodC)
        cardLogC.addView(inNomC)
        cardLogC.addView(wrapPinC)
        cardLogC.addView(btnEntrarCaja)
        cardLogC.addView(txtAvisoPrivacidadCajero)
        cardLogC.addView(btnRegresarLoginCajero)
        layoutLoginCajero.addView(cardLogC)

        // 5. BIENVENIDA & ASISTENTE
        layoutBienvenida = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL; visibility = View.GONE }
        val cardBv = crearTarjetaFintech(this)
        cardBv.addView(ImageView(this).apply { setImageResource(R.drawable.logo_horizontal); adjustViewBounds = true; scaleType = ImageView.ScaleType.FIT_CENTER })
        cardBv.addView(TextView(this).apply { text = "“¡NotiAlDía: Voz para Yape y Plin en tu negocio!”"; textSize = 16f; setTypeface(null, Typeface.BOLD); setTextColor(Color.parseColor(COLOR_PRIMARY)); setPadding(0, 16, 0, 16) })
        cardBv.addView(crearBotonPrimario(this, "Comenzar Configuración ➡️") { mostrarSeccion(layoutPermiso1Lector) })
        layoutBienvenida.addView(cardBv)

        // ASISTENTE 1
        layoutPermiso1Lector = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL; visibility = View.GONE }
        val cardP1 = crearTarjetaFintech(this)
        cardP1.addView(TextView(this).apply { text = "🔔 Paso 1 de 3: Lector de Notificaciones"; textSize = 18f; setTypeface(null, Typeface.BOLD); setTextColor(Color.parseColor(COLOR_PRIMARY)) })
        cardP1.addView(TextView(this).apply { text = "🔒 100% Seguro: NotiAlDía NO toca tu dinero ni pide claves bancarias. Solo escucha el aviso para cantar el cobro por el altavoz y guardarlo automáticamente."; textSize = 13f; setTextColor(Color.parseColor("#475569")); setPadding(0, 8, 0, 12) })
        cardP1.addView(crearBotonPrimario(this, "ACTIVAR LECTOR DE NOTIFICACIONES") { mostrarDivulgacionProminenteNotificaciones() })
        cardP1.addView(Button(this).apply { text = "⚠️ ¿Te sale 'Ajuste restringido'? Toca aquí"; setTextColor(Color.parseColor("#B45309")); setBackgroundColor(Color.TRANSPARENT); setOnClickListener { mostrarDialogoAjustesRestringidos() } })
        cardP1.addView(crearBotonSecundario(this, "Siguiente Paso ➡️") { mostrarSeccion(layoutPermiso2Alertas) })
        layoutPermiso1Lector.addView(cardP1)

        // ASISTENTE 2
        layoutPermiso2Alertas = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL; visibility = View.GONE }
        val cardP2 = crearTarjetaFintech(this)
        cardP2.addView(TextView(this).apply { text = "📲 Paso 2 de 3: Alertas en Pantalla"; textSize = 18f; setTypeface(null, Typeface.BOLD); setTextColor(Color.parseColor(COLOR_PRIMARY)) })
        cardP2.addView(TextView(this).apply { text = "🔔 Necesario para que tu teléfono vibre y muestre el pago en la barra superior incluso con la pantalla apagada."; textSize = 13f; setTextColor(Color.parseColor("#475569")); setPadding(0, 8, 0, 12) })
        cardP2.addView(crearBotonPrimario(this, "ACTIVAR NOTIFICACIONES") {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) requestPermissions(arrayOf(Manifest.permission.POST_NOTIFICATIONS), 101)
        })
        cardP2.addView(crearBotonSecundario(this, "Siguiente Paso ➡️") { mostrarSeccion(layoutPermiso3Bateria) })
        layoutPermiso2Alertas.addView(cardP2)

        // ASISTENTE 3
        layoutPermiso3Bateria = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL; visibility = View.GONE }
        val cardP3 = crearTarjetaFintech(this)
        cardP3.addView(TextView(this).apply { text = "🔋 Paso 3 de 3: Segundo Plano (${obtenerNombreMarcaDetectada()})"; textSize = 18f; setTypeface(null, Typeface.BOLD); setTextColor(Color.parseColor(COLOR_PRIMARY)) })
        cardP3.addView(TextView(this).apply { text = "⚡ Evita que tu celular ${obtenerNombreMarcaDetectada()} congele la voz al cerrar la app. Activa el botón de batería y el inicio en segundo plano de tu marca:"; textSize = 13f; setTextColor(Color.parseColor("#475569")); setPadding(0, 8, 0, 12) })
        cardP3.addView(crearBotonPrimario(this, "1. OPTIMIZAR BATERÍA DE ANDROID") { solicitarSinRestriccionesBateria() })
        cardP3.addView(crearBotonPrimario(this, "2. AUTORIZAR SEGUNDO PLANO (${obtenerNombreMarcaDetectada().uppercase(Locale.ROOT)}) 🛡️") {
            abrirAjusteSegundoPlanoMultimarca()
        }.apply {
            background = crearBordeRedondo("#D97706", "#B45309", 18f)
        })
        cardP3.addView(crearBotonSecundario(this, "Finalizar y Entrar a la App 🚀") {
            prefs.edit().putBoolean("asistente_permisos_listo", true).apply()
            entrarDirectoAlSistema()
        })
        layoutPermiso3Bateria.addView(cardP3)

        // =========================================================================
        // DASHBOARD 3 PESTAÑAS (FINTECH MATERIAL 3)
        // =========================================================================
        layoutAppPrincipal = RelativeLayout(this).apply { visibility = View.GONE }
        scrollPrincipal = ScrollView(this).apply {
            setPadding(dp(14), dp(10), dp(14), dp(96))
            clipToPadding = false
            isVerticalScrollBarEnabled = false
        }
        val containerTabs = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL }
        scrollPrincipal.addView(containerTabs)

        // TAB 1: CAJA / POS CON TECLADO TÁCTIL
        tabCajaPOS = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL }
        val barraSubCaja = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL; gravity = Gravity.CENTER_VERTICAL; setPadding(dp(2), dp(2), dp(2), dp(10)) }
        txtInfoCajero = TextView(this).apply { textSize = 14f; setTypeface(null, Typeface.BOLD); setTextColor(Color.parseColor(if (esModoOscuro) "#F8FAFC" else "#0F172A")); layoutParams = LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f) }
        switchVozCaja = Switch(this).apply { text = "🔊 "; isChecked = prefs.getBoolean("voz_activa", true); setOnCheckedChangeListener { _, isChecked -> prefs.edit().putBoolean("voz_activa", isChecked).apply() } }
        val btnKeepScreen = Button(this).apply {
            text = "💡 OFF"
            textSize = 11f
            setTypeface(null, Typeface.BOLD)
            isAllCaps = false
            setTextColor(Color.parseColor("#854D0E"))
            background = crearBordeRedondo("#FEF9C3", "#FDE047", 12f)
            setPadding(dp(10), dp(6), dp(10), dp(6))
            minHeight = dp(34)
            minimumHeight = dp(34)
            minWidth = 0
            minimumWidth = 0
            aplicarEfectoPresion(this)
            var encendida = false
            setOnClickListener {
                encendida = !encendida
                if (encendida) {
                    window.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
                    text = "💡 ON"
                    background = crearBordeRedondo("#10B981", "#059669", 12f)
                    setTextColor(Color.WHITE)
                    Toast.makeText(this@MainActivity, "💡 Pantalla activa: no se apagará", Toast.LENGTH_SHORT).show()
                } else {
                    window.clearFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
                    text = "💡 OFF"
                    background = crearBordeRedondo("#FEF9C3", "#FDE047", 12f)
                    setTextColor(Color.parseColor("#854D0E"))
                    Toast.makeText(this@MainActivity, "💡 Pantalla fija desactivada", Toast.LENGTH_SHORT).show()
                }
            }
        }
        val btnLetraGrandeCaja = Button(this).apply {
            text = if (esLetraGrande) "🔍 A+ ON" else "🔍 A+"
            textSize = 11f
            setTypeface(null, Typeface.BOLD)
            isAllCaps = false
            setTextColor(if (esLetraGrande) Color.WHITE else Color.parseColor(COLOR_PRIMARY))
            background = crearBordeRedondo(if (esLetraGrande) COLOR_PRIMARY else (if (esModoOscuro) "#2E1A38" else "#F3E8F7"), if (esLetraGrande) "#581C87" else "#D8B4E2", 12f)
            setPadding(dp(10), dp(6), dp(10), dp(6))
            minHeight = dp(34)
            minimumHeight = dp(34)
            minWidth = 0
            minimumWidth = 0
            layoutParams = LinearLayout.LayoutParams(LinearLayout.LayoutParams.WRAP_CONTENT, LinearLayout.LayoutParams.WRAP_CONTENT).apply {
                setMargins(dp(4), 0, dp(4), 0)
            }
            aplicarEfectoPresion(this)
            setOnClickListener {
                esLetraGrande = !esLetraGrande
                prefs.edit().putBoolean("modo_letra_grande", esLetraGrande).putInt("restaurar_pestaña", 1).apply()
                Toast.makeText(
                    this@MainActivity,
                    if (esLetraGrande) "👓 Modo Letra Grande activado (Especial para vista cansada)" else "🔤 Tamaño de letra normal activado",
                    Toast.LENGTH_SHORT
                ).show()
                recreate()
            }
        }
        val btnSalirCaj = Button(this).apply {
            text = "SALIR"
            textSize = 10.5f
            setTypeface(null, Typeface.BOLD)
            setTextColor(Color.parseColor("#FFFFFF"))
            background = crearDegradadoRedondo("#EF4444", "#DC2626", "#DC2626", 12f, 0f)
            setPadding(dp(10), dp(6), dp(10), dp(6))
            minHeight = dp(34)
            minimumHeight = dp(34)
            minWidth = 0
            minimumWidth = 0
            layoutParams = LinearLayout.LayoutParams(LinearLayout.LayoutParams.WRAP_CONTENT, LinearLayout.LayoutParams.WRAP_CONTENT).apply {
                setMargins(dp(4), 0, 0, 0)
            }
            aplicarEfectoPresion(this)
            setOnClickListener { confirmarCierreDeTurno() }
        }
        barraSubCaja.addView(txtInfoCajero); barraSubCaja.addView(switchVozCaja); barraSubCaja.addView(btnLetraGrandeCaja); barraSubCaja.addView(btnKeepScreen); barraSubCaja.addView(btnSalirCaj)

        // Selector de Modo de Frases de Voz (Motivador, Barrio o Directo sin remate)
        val filaModosFrase = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            weightSum = 3f
            setPadding(0, 0, 0, 10)
        }
        btnModoFraseMotivadora = Button(this).apply {
            text = "💼 Motivador"
            textSize = 11f
            setTypeface(null, Typeface.BOLD)
            isAllCaps = false
            setPadding(8, 10, 8, 10)
            layoutParams = LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f).apply {
                setMargins(0, 0, 4, 0)
            }
            setOnClickListener {
                prefs.edit().putString("modo_frases_voz", "MOTIVADOR").apply()
                actualizarBotonesModoFrase(prefs)
                Toast.makeText(this@MainActivity, "💼 Modo Frases Motivadoras activado", Toast.LENGTH_SHORT).show()
                if (vozLista) {
                    motorVozCajero?.speak("Modo frases motivadoras activado. ¡A seguir vendiendo!", TextToSpeech.QUEUE_FLUSH, null, "MODO_MOTIVADOR")
                }
            }
        }
        btnModoFraseBarrio = Button(this).apply {
            text = "😎 Barrio"
            textSize = 11f
            setTypeface(null, Typeface.BOLD)
            isAllCaps = false
            setPadding(8, 10, 8, 10)
            layoutParams = LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f).apply {
                setMargins(4, 0, 4, 0)
            }
            setOnClickListener {
                prefs.edit().putString("modo_frases_voz", "BARRIO").apply()
                actualizarBotonesModoFrase(prefs)
                Toast.makeText(this@MainActivity, "😎 Modo Barrio activado (120 frases según monto)", Toast.LENGTH_SHORT).show()
                if (vozLista) {
                    motorVozCajero?.speak("Modo barrio activado. ¡Habla causa, esa platita no duerme!", TextToSpeech.QUEUE_FLUSH, null, "MODO_BARRIO")
                }
            }
        }
        btnModoFraseDirecto = Button(this).apply {
            text = "🎯 Directo"
            textSize = 11f
            setTypeface(null, Typeface.BOLD)
            isAllCaps = false
            setPadding(8, 10, 8, 10)
            layoutParams = LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f).apply {
                setMargins(4, 0, 0, 0)
            }
            setOnClickListener {
                prefs.edit().putString("modo_frases_voz", "DIRECTO").apply()
                actualizarBotonesModoFrase(prefs)
                Toast.makeText(this@MainActivity, "🎯 Modo Directo activado (solo método, monto y nombre)", Toast.LENGTH_SHORT).show()
                if (vozLista) {
                    motorVozCajero?.speak("Modo directo activado", TextToSpeech.QUEUE_FLUSH, null, "MODO_DIRECTO")
                }
            }
        }
        filaModosFrase.addView(btnModoFraseMotivadora)
        filaModosFrase.addView(btnModoFraseBarrio)
        filaModosFrase.addView(btnModoFraseDirecto)
        actualizarBotonesModoFrase(prefs)

        // Filtro Fechas Admin
        cardFiltroFechas = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            background = crearBordeRedondo(if (esModoOscuro) "#1E293B" else "#FFFFFF", if (esModoOscuro) "#334155" else "#E2E8F0", 16f)
            elevation = dpF(2f)
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
                outlineSpotShadowColor = Color.parseColor("#140F172A")
                outlineAmbientShadowColor = Color.parseColor("#0D0F172A")
            }
            setPadding(dp(12), dp(10), dp(12), dp(10))
            layoutParams = LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT).apply { setMargins(0, 0, 0, dp(10)) }
        }
        txtTituloPeriodo = TextView(this).apply {
            text = "📅 Período: Ventas de Hoy"
            textSize = 12.5f
            setTypeface(Typeface.create("sans-serif-medium", Typeface.BOLD))
            setTextColor(Color.parseColor(if (esModoOscuro) "#E9D5FF" else COLOR_PRIMARY))
            setPadding(dp(2), 0, 0, dp(8))
        }
        val rowF = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL }

        btnFiltroHoy = Button(this).apply {
            text = "Hoy"; textSize = 12f; isAllCaps = false; setTypeface(null, Typeface.BOLD)
            background = crearDegradadoRedondo("#7A2491", "#561666", "#561666", 12f, 0f)
            setTextColor(Color.WHITE)
            minHeight = dp(38); minimumHeight = dp(38)
            layoutParams = LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f).apply { setMargins(0, 0, dp(4), 0) }
            aplicarEfectoPresion(this)
            setOnClickListener { fechaSeleccionadaFiltro = ""; txtTituloPeriodo.text = "📅 Período: Ventas de Hoy"; consultarCobrosServidorUnaVez() }
        }
        btnFiltroAyer = Button(this).apply {
            text = "Ayer"; textSize = 12f; isAllCaps = false; setTypeface(null, Typeface.BOLD)
            background = crearBordeRedondo(if (esModoOscuro) "#334155" else "#F1F5F9", if (esModoOscuro) "#475569" else "#E2E8F0", 12f)
            setTextColor(Color.parseColor(if (esModoOscuro) "#E2E8F0" else "#475569"))
            minHeight = dp(38); minimumHeight = dp(38)
            layoutParams = LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f).apply { setMargins(dp(4), 0, dp(4), 0) }
            aplicarEfectoPresion(this)
            setOnClickListener { val c = Calendar.getInstance().apply { add(Calendar.DATE, -1) }; fechaSeleccionadaFiltro = SimpleDateFormat("dd/MM/yyyy", Locale.getDefault()).format(c.time); txtTituloPeriodo.text = "📅 Período: Ayer ($fechaSeleccionadaFiltro)"; consultarCobrosServidorUnaVez() }
        }
        btnFiltroCalendario = Button(this).apply {
            text = "📆 Calendario"; textSize = 12f; isAllCaps = false; setTypeface(null, Typeface.BOLD)
            background = crearBordeRedondo(if (esModoOscuro) "#334155" else "#F1F5F9", if (esModoOscuro) "#475569" else "#E2E8F0", 12f)
            setTextColor(Color.parseColor(if (esModoOscuro) "#E2E8F0" else "#475569"))
            minHeight = dp(38); minimumHeight = dp(38)
            layoutParams = LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1.25f).apply { setMargins(dp(4), 0, 0, 0) }
            aplicarEfectoPresion(this)
            setOnClickListener { abrirSelectorCalendario() }
        }

        rowF.addView(btnFiltroHoy); rowF.addView(btnFiltroAyer); rowF.addView(btnFiltroCalendario)
        cardFiltroFechas.addView(txtTituloPeriodo); cardFiltroFechas.addView(rowF)

        // Indicador Anti-Estafa (Latido del Celular del Dueño en Línea)
        txtEstadoReceptorDueno = TextView(this).apply {
            text = "🟢 Escudo Anti-Yape Falso Activo • Verificando línea en tiempo real..."
            textSize = 11.5f
            setTypeface(Typeface.create("sans-serif-medium", Typeface.BOLD))
            setTextColor(Color.parseColor(if (esModoOscuro) "#6EE7B7" else "#065F46"))
            background = crearBordeRedondo(if (esModoOscuro) "#064E3B" else "#ECFDF5", if (esModoOscuro) "#059669" else "#A7F3D0", 14f)
            setPadding(dp(14), dp(10), dp(14), dp(10))
            aplicarIconoVectorialIzquierda(this, R.drawable.ic_shield_check, if (esModoOscuro) "#34D399" else "#059669", 16)
            layoutParams = LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT).apply {
                setMargins(0, 0, 0, dp(10))
            }
        }

        // Tarjeta Total con Desglose Yape vs Plin
        val cardTotal = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            background = crearDegradadoRedondo(
                if (esModoOscuro) "#261636" else "#FFFFFF",
                if (esModoOscuro) "#1E293B" else "#FAF5FF",
                if (esModoOscuro) "#581C87" else "#E9D5FF",
                22f,
                1f
            )
            setPadding(dp(18), dp(16), dp(18), dp(16))
            elevation = dpF(6f)
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
                outlineSpotShadowColor = Color.parseColor("#246B1D7B")
                outlineAmbientShadowColor = Color.parseColor("#140F172A")
            }
            layoutParams = LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT).apply { setMargins(0, 0, 0, dp(12)) }
        }
        val rowTH = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL; gravity = Gravity.CENTER_VERTICAL }
        val lblT = TextView(this).apply {
            text = "TOTAL DEL PERÍODO"
            textSize = 11.5f
            letterSpacing = 0.06f
            setTextColor(Color.parseColor(if (esModoOscuro) "#C084FC" else "#7E22CE"))
            setTypeface(Typeface.create("sans-serif-medium", Typeface.BOLD))
            layoutParams = LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f)
        }
        btnOcultarSaldo = Button(this).apply {
            text = "👁️"; textSize = 14f; minWidth = 0; minimumWidth = 0; minHeight = dp(36); minimumHeight = dp(36)
            background = crearBordeRedondo(if (esModoOscuro) "#334155" else "#FFFFFF", if (esModoOscuro) "#475569" else "#E9D5FF", 12f)
            setPadding(dp(10), dp(4), dp(10), dp(4))
            layoutParams = LinearLayout.LayoutParams(LinearLayout.LayoutParams.WRAP_CONTENT, LinearLayout.LayoutParams.WRAP_CONTENT).apply { setMargins(0, 0, dp(6), 0) }
            aplicarEfectoPresion(this)
            setOnClickListener { saldoOculto = !saldoOculto; actualizarVistaSaldo() }
        }
        val btnRefresh = Button(this).apply {
            text = ""; minWidth = dp(36); minimumWidth = dp(36); minHeight = dp(36); minimumHeight = dp(36)
            layoutParams = LinearLayout.LayoutParams(dp(36), dp(36))
            background = crearBordeRedondo(if (esModoOscuro) "#334155" else "#FFFFFF", if (esModoOscuro) "#475569" else "#E9D5FF", 12f)
            setPadding(dp(9), dp(9), dp(9), dp(9))
            aplicarIconoVectorialIzquierda(this, R.drawable.ic_refresh, if (esModoOscuro) "#E9D5FF" else COLOR_PRIMARY, 18)
            compoundDrawablePadding = 0
            aplicarEfectoPresion(this)
            setOnClickListener { consultarCobrosServidorUnaVez() }
        }
        rowTH.addView(lblT); rowTH.addView(btnOcultarSaldo); rowTH.addView(btnRefresh)
        txtTotalHoyCaja = TextView(this).apply {
            text = "S/ 0.00"
            textSize = 34f
            setTypeface(Typeface.create("sans-serif-black", Typeface.BOLD))
            fontFeatureSettings = "tnum"
            setTextColor(Color.parseColor(if (esModoOscuro) "#FFFFFF" else "#4A1259"))
            setPadding(0, dp(6), 0, dp(2))
        }
        txtDesgloseYapePlin = TextView(this).apply {
            text = "💜 Yape: S/ 0.00   |   🩵 Plin: S/ 0.00   |   📋 0 cobros"
            textSize = 12f
            fontFeatureSettings = "tnum"
            setTypeface(Typeface.create("sans-serif-medium", Typeface.BOLD))
            setTextColor(Color.parseColor(if (esModoOscuro) "#CBD5E1" else "#475569"))
            setPadding(0, dp(4), 0, dp(8))
        }
        val trackProporcion = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            background = crearBordeRedondo(if (esModoOscuro) "#334155" else "#EDE9FE", if (esModoOscuro) "#334155" else "#EDE9FE", 99f)
            layoutParams = LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, dp(6))
            weightSum = 100f
        }
        barraProgresoYapeSegment = View(this).apply {
            background = crearDegradadoRedondo("#8B5CF6", "#6B1D7B", "#6B1D7B", 99f, 0f)
            layoutParams = LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.MATCH_PARENT, 50f)
        }
        barraProgresoPlinSegment = View(this).apply {
            background = crearDegradadoRedondo("#06B6D4", "#0284C7", "#0284C7", 99f, 0f)
            layoutParams = LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.MATCH_PARENT, 50f)
        }
        trackProporcion.addView(barraProgresoYapeSegment)
        trackProporcion.addView(barraProgresoPlinSegment)
        cardTotal.addView(rowTH); cardTotal.addView(txtTotalHoyCaja); cardTotal.addView(txtDesgloseYapePlin); cardTotal.addView(trackProporcion)

        // Visor Limpio de Códigos QR Oficiales de Mostrador (Yape 💜 + Plin 🩵 en simultáneo)
        val cardPOS = crearTarjetaFintech(this)
        val txtTituloQrMostrador = TextView(this).apply {
            text = "📱 Códigos QR Oficiales de Mostrador (Yape y Plin)"
            textSize = 15f
            setTypeface(null, Typeface.BOLD)
            setTextColor(Color.parseColor(COLOR_PRIMARY))
            gravity = Gravity.CENTER
            setPadding(0, 2, 0, 8)
        }
        imgQrPOS = ImageView(this).apply {
            layoutParams = LinearLayout.LayoutParams(520, 520).apply {
                gravity = Gravity.CENTER_HORIZONTAL
                setMargins(0, 10, 0, 10)
            }
            scaleType = ImageView.ScaleType.FIT_CENTER
            visibility = View.GONE
        }
        txtMontoQrPOS = TextView(this).apply {
            textSize = 14f
            setTypeface(null, Typeface.BOLD)
            setTextColor(Color.parseColor(COLOR_PRIMARY))
            gravity = Gravity.CENTER
            visibility = View.GONE
        }

        val filaBotonesQrMostrador = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            weightSum = 2f
        }

        btnMostrarQrYapePOS = Button(this).apply {
            text = "💜 MOSTRAR QR YAPE"
            textSize = 12f
            isAllCaps = false
            setTypeface(Typeface.create("sans-serif-medium", Typeface.BOLD))
            setTextColor(Color.WHITE)
            val shapeY = crearDegradadoRedondo("#8B29A1", "#5B146B", "#5B146B", 16f, 0f)
            background = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.LOLLIPOP) RippleDrawable(ColorStateList.valueOf(Color.parseColor("#33FFFFFF")), shapeY, null) else shapeY
            minHeight = dp(50); minimumHeight = dp(50)
            elevation = dpF(3f)
            setPadding(dp(12), dp(12), dp(12), dp(12))
            layoutParams = LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f).apply {
                setMargins(0, dp(4), dp(5), dp(4))
            }
            aplicarEfectoPresion(this)
            setOnClickListener {
                alternarQrMostrador("YAPE", prefs)
            }
        }

        btnMostrarQrPlinPOS = Button(this).apply {
            text = "🩵 MOSTRAR QR PLIN"
            textSize = 12f
            isAllCaps = false
            setTypeface(Typeface.create("sans-serif-medium", Typeface.BOLD))
            setTextColor(Color.WHITE)
            val shapeP = crearDegradadoRedondo("#0EA5E9", "#0369A1", "#0369A1", 16f, 0f)
            background = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.LOLLIPOP) RippleDrawable(ColorStateList.valueOf(Color.parseColor("#33FFFFFF")), shapeP, null) else shapeP
            minHeight = dp(50); minimumHeight = dp(50)
            elevation = dpF(3f)
            setPadding(dp(12), dp(12), dp(12), dp(12))
            layoutParams = LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f).apply {
                setMargins(dp(5), dp(4), 0, dp(4))
            }
            aplicarEfectoPresion(this)
            setOnClickListener {
                alternarQrMostrador("PLIN", prefs)
            }
        }

        filaBotonesQrMostrador.addView(btnMostrarQrYapePOS)
        filaBotonesQrMostrador.addView(btnMostrarQrPlinPOS)
        cardPOS.addView(txtTituloQrMostrador)
        cardPOS.addView(filaBotonesQrMostrador)
        cardPOS.addView(imgQrPOS)
        cardPOS.addView(txtMontoQrPOS)

        // Historial con Buscador Rápido y Botón "🔊 Repetir Último"
        val cardHist = crearTarjetaFintech(this)
        val filaCabeceraHist = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            setPadding(0, 0, 0, 8)
        }
        val txtTitCobrosVivo = TextView(this).apply {
            text = "📋 Cobros en Vivo:"
            textSize = 15f
            setTypeface(null, Typeface.BOLD)
            setTextColor(Color.parseColor(if (esModoOscuro) "#F8FAFC" else "#0F172A"))
            layoutParams = LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f)
        }
        val btnRepetirUltimo = Button(this).apply {
            text = "🔊 Repetir Último"
            textSize = 11.5f
            isAllCaps = false
            setTypeface(Typeface.create("sans-serif-medium", Typeface.BOLD))
            setTextColor(Color.parseColor(if (esModoOscuro) "#E9D5FF" else COLOR_PRIMARY))
            background = crearBordeRedondo(if (esModoOscuro) "#2E1A38" else "#F3E8F7", if (esModoOscuro) "#6B21A8" else "#E9D5FF", 12f)
            minHeight = dp(36); minimumHeight = dp(36)
            setPadding(dp(12), dp(6), dp(12), dp(6))
            aplicarEfectoPresion(this)
            setOnClickListener { repetirUltimoCobroPorVoz() }
        }
        filaCabeceraHist.addView(txtTitCobrosVivo)
        filaCabeceraHist.addView(btnRepetirUltimo)

        val filaBuscadorCobros = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            background = crearBordeRedondo(
                if (esModoOscuro) "#0F172A" else "#F8FAFC",
                if (esModoOscuro) "#334155" else "#CBD5E1",
                14f
            )
            setPadding(dp(12), dp(4), dp(4), dp(4))
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            ).apply { setMargins(0, 0, 0, dp(10)) }
        }

        val btnLimpiarBusqueda = TextView(this).apply {
            text = "✕"
            textSize = 14f
            gravity = Gravity.CENTER
            setTypeface(null, Typeface.BOLD)
            setTextColor(Color.parseColor(if (esModoOscuro) "#94A3B8" else "#64748B"))
            visibility = View.GONE
            layoutParams = LinearLayout.LayoutParams(dp(34), dp(34))
            aplicarEfectoPresion(this)
        }

        val ejecutarBusqueda = {
            actualizarListaCaja(ultimoArrayCobrosCache)
            try {
                val imm = getSystemService(Context.INPUT_METHOD_SERVICE) as InputMethodManager
                imm.hideSoftInputFromWindow(inBuscarCobroCaja.windowToken, 0)
            } catch (_: Exception) {}
            inBuscarCobroCaja.clearFocus()
        }

        inBuscarCobroCaja = EditText(this).apply {
            hint = "Buscar cliente, monto u hora..."
            textSize = 13.5f
            isSingleLine = true
            maxLines = 1
            imeOptions = EditorInfo.IME_ACTION_SEARCH
            setBackgroundColor(Color.TRANSPARENT)
            setTextColor(Color.parseColor(if (esModoOscuro) "#F8FAFC" else "#0F172A"))
            setHintTextColor(Color.parseColor(if (esModoOscuro) "#64748B" else "#94A3B8"))
            setPadding(dp(4), dp(8), dp(4), dp(8))
            layoutParams = LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f)
            setOnEditorActionListener { _, actionId, event ->
                if (actionId == EditorInfo.IME_ACTION_SEARCH ||
                    (event != null && event.keyCode == KeyEvent.KEYCODE_ENTER && event.action == KeyEvent.ACTION_DOWN)
                ) {
                    ejecutarBusqueda()
                    true
                } else {
                    false
                }
            }
            addTextChangedListener(object : android.text.TextWatcher {
                override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
                override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
                    btnLimpiarBusqueda.visibility = if (s.isNullOrBlank()) View.GONE else View.VISIBLE
                    actualizarListaCaja(ultimoArrayCobrosCache)
                }
                override fun afterTextChanged(s: android.text.Editable?) {}
            })
        }

        btnLimpiarBusqueda.setOnClickListener {
            inBuscarCobroCaja.setText("")
            ejecutarBusqueda()
        }

        val btnBuscarLupa = ImageButton(this).apply {
            setImageResource(R.drawable.ic_search)
            scaleType = ImageView.ScaleType.CENTER_INSIDE
            contentDescription = "Buscar cobros"
            background = crearDegradadoRedondo("#7A2491", "#561666", "#561666", 11f, 0f)
            setPadding(dp(9), dp(9), dp(9), dp(9))
            layoutParams = LinearLayout.LayoutParams(dp(40), dp(40)).apply { setMargins(dp(4), 0, 0, 0) }
            aplicarEfectoPresion(this)
            setOnClickListener { ejecutarBusqueda() }
        }

        filaBuscadorCobros.addView(inBuscarCobroCaja)
        filaBuscadorCobros.addView(btnLimpiarBusqueda)
        filaBuscadorCobros.addView(btnBuscarLupa)

        layoutListaCobrosCaja = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL }
        cardHist.addView(filaCabeceraHist)
        cardHist.addView(filaBuscadorCobros)
        cardHist.addView(layoutListaCobrosCaja)
        cardHist.addView(crearBotonSecundario(this, "📲 Enviar Cuadre por WhatsApp") { enviarCuadrePorWhatsApp() })
        cardHist.addView(crearBotonSecundario(this, "📊 Descargar mi Excel (Google Sheets)") { descargarOesAbrirGoogleSheet() })

        tabCajaPOS.addView(barraSubCaja); tabCajaPOS.addView(filaModosFrase); tabCajaPOS.addView(txtEstadoReceptorDueno); tabCajaPOS.addView(cardFiltroFechas); tabCajaPOS.addView(cardTotal); tabCajaPOS.addView(cardPOS); tabCajaPOS.addView(cardHist)

        // TAB 2: CAJEROS
        tabCajeros = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL; visibility = View.GONE }
        val cardCod = crearTarjetaFintech(this)
        txtBannerCodigoCajeros = TextView(this).apply {
            text = "🔑 ••••••••"
            textSize = 24f
            setTypeface(null, Typeface.BOLD)
            setTextColor(Color.parseColor("#1D4ED8"))
            setPadding(0, 6, 0, 8)
            layoutParams = LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f)
        }
        btnToggleVerCodigoTienda = Button(this).apply {
            text = "👁️ Mostrar"
            textSize = 12f
            setTypeface(null, Typeface.BOLD)
            setTextColor(Color.parseColor(COLOR_PRIMARY))
            background = crearBordeRedondo("#F3E8F7", "#D8B4E2", 14f)
            setPadding(18, 10, 18, 10)
            setOnClickListener {
                codigoTiendaOculto = !codigoTiendaOculto
                actualizarVistaCodigoTienda(prefs)
            }
        }
        val filaCodigoTienda = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            setPadding(0, 4, 0, 6)
            addView(txtBannerCodigoCajeros)
            addView(btnToggleVerCodigoTienda)
        }
        cardCod.addView(TextView(this).apply { text = "Punto de Caja para Celulares 🏪"; textSize = 16f; setTypeface(null, Typeface.BOLD); setTextColor(Color.parseColor(COLOR_PRIMARY)) })
        cardCod.addView(TextView(this).apply {
            text = "🔒 Código protegido para evitar miradas de terceros. Toca '👁️ Mostrar' o '📋 Copiar' para compartirlo con tu cajero."
            textSize = 12f
            setTextColor(Color.parseColor("#64748B"))
            setPadding(0, 4, 0, 4)
        })
        cardCod.addView(filaCodigoTienda)
        cardCod.addView(crearBotonPrimario(this, "📋 Copiar Código") {
            val cod = prefs.getString("codigo_tienda", "") ?: ""
            (getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager).setPrimaryClip(ClipData.newPlainText("Codigo", cod))
            Toast.makeText(this, "✅ Código copiado al portapapeles", Toast.LENGTH_SHORT).show()
        })
        tabCajeros.addView(cardCod)

        val cardNewCaj = crearTarjetaFintech(this)
        val inNCaj = crearInputFintech(this, "Nombre del Cajero (Ej: Carlos)")
        val filaPinNuevoCaj = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
        }
        var pinNuevoVisible = false
        val inPCaj = crearInputFintech(this, "PIN secreto (4 dígitos ••••)").apply {
            inputType = android.text.InputType.TYPE_CLASS_NUMBER or android.text.InputType.TYPE_NUMBER_VARIATION_PASSWORD
            layoutParams = LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f).apply {
                setMargins(0, 4, 8, 10)
            }
        }
        val btnVerPinNuevo = Button(this).apply {
            text = "👁️"
            textSize = 14f
            background = crearBordeRedondo("#F1F5F9", "#CBD5E1", 14f)
            setPadding(16, 14, 16, 14)
            layoutParams = LinearLayout.LayoutParams(LinearLayout.LayoutParams.WRAP_CONTENT, LinearLayout.LayoutParams.WRAP_CONTENT).apply {
                setMargins(0, 4, 0, 10)
            }
            setOnClickListener {
                pinNuevoVisible = !pinNuevoVisible
                inPCaj.inputType = if (pinNuevoVisible) {
                    android.text.InputType.TYPE_CLASS_NUMBER
                } else {
                    android.text.InputType.TYPE_CLASS_NUMBER or android.text.InputType.TYPE_NUMBER_VARIATION_PASSWORD
                }
                inPCaj.setSelection(inPCaj.text.length)
                text = if (pinNuevoVisible) "🙈" else "👁️"
            }
        }
        filaPinNuevoCaj.addView(inPCaj)
        filaPinNuevoCaj.addView(btnVerPinNuevo)

        layoutListaCajerosAdmin = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL }
        lateinit var btnSaveCaj: Button
        btnSaveCaj = crearBotonPrimario(this, "➕ Crear Cajero Nuevo") {
            if (procesandoCrearCajero) return@crearBotonPrimario
            val n = inNCaj.text.toString().trim()
            val p = inPCaj.text.toString().trim()
            val cod = prefs.getString("codigo_tienda", "") ?: ""
            if (n.isNotEmpty() && p.length >= 4) {
                // Evitar duplicar si el cajero con ese mismo nombre ya existe en la lista
                val arrExistente = JSONArray(prefs.getString("lista_cajeros", "[]") ?: "[]")
                for (idx in 0 until arrExistente.length()) {
                    if (arrExistente.getJSONObject(idx).optString("nombre", "").equals(n, ignoreCase = true)) {
                        Toast.makeText(this, "⚠️ Ya existe un cajero llamado '$n'", Toast.LENGTH_SHORT).show()
                        return@crearBotonPrimario
                    }
                }
                procesandoCrearCajero = true
                btnSaveCaj.isEnabled = false
                btnSaveCaj.text = "⏳ Guardando cajero..."
                CoroutineScope(Dispatchers.IO).launch {
                    try {
                        val json = JSONObject().apply { put("accion", "crear_cajero"); put("codigoTienda", cod); put("nombreCajero", n); put("pinCajero", p) }
                        val b = json.toString().toRequestBody("application/json; charset=utf-8".toMediaType())
                        client.newCall(Request.Builder().url(SERVIDOR_URL).post(b).build()).execute().close()
                    } catch (e: Exception) {}
                    withContext(Dispatchers.Main) {
                        procesandoCrearCajero = false
                        btnSaveCaj.isEnabled = true
                        btnSaveCaj.text = "➕ Crear Cajero Nuevo"
                    }
                }
                agregarCajeroLocal(prefs, n, p)
                inNCaj.setText("")
                inPCaj.setText("")
                pinNuevoVisible = false
                inPCaj.inputType = android.text.InputType.TYPE_CLASS_NUMBER or android.text.InputType.TYPE_NUMBER_VARIATION_PASSWORD
                btnVerPinNuevo.text = "👁️"
                recargarListaCajeros(prefs)
                Toast.makeText(this, "✅ Cajero creado con PIN oculto y protegido", Toast.LENGTH_SHORT).show()
            } else {
                Toast.makeText(this, "Ingresa nombre y un PIN de al menos 4 dígitos", Toast.LENGTH_SHORT).show()
            }
        }
        cardNewCaj.addView(TextView(this).apply { text = "👥 Cajeros Autorizados (PIN Protegido):"; textSize = 16f; setTypeface(null, Typeface.BOLD); setTextColor(Color.parseColor(COLOR_PRIMARY)) })
        cardNewCaj.addView(inNCaj); cardNewCaj.addView(filaPinNuevoCaj); cardNewCaj.addView(btnSaveCaj); cardNewCaj.addView(layoutListaCajerosAdmin)
        tabCajeros.addView(cardNewCaj)

        val cardQRTab = crearTarjetaFintech(this)
        cardQRTab.addView(TextView(this).apply { text = "📸 Configurar mis Códigos QR (Yape 💜 y Plin 🩵)"; textSize = 16f; setTypeface(null, Typeface.BOLD); setTextColor(Color.parseColor(COLOR_PRIMARY)) })
        cardQRTab.addView(TextView(this).apply {
            text = "Puedes subir la captura de tu QR de Yape y también la captura de tu QR de Plin para que ambos funcionen al mismo tiempo en tu mostrador."
            textSize = 12f
            setTextColor(Color.parseColor("#64748B"))
            setPadding(0, 4, 0, 8)
        })
        cardQRTab.addView(Button(this).apply { text = "▶️ Ver Tutorial: Cómo obtener mi código QR"; setTextColor(Color.parseColor("#2563EB")); setBackgroundColor(Color.TRANSPARENT); textSize = 13f; setOnClickListener { startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(URL_TUTORIAL_QR))) } })

        layoutContenedorQR = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL }

        layoutAccionAdjuntarQr = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL }
        val btnAdjuntarImgQR = crearBotonSecundario(this, "💜 Adjuntar Captura de mi QR de YAPE (Galería)") {
            abrirGaleriaParaQR(REQ_SELECCIONAR_IMAGEN_QR_YAPE)
        }
        txtPreviaQrDetectado = TextView(this).apply {
            text = "Sube la foto o captura de tu QR de Yape."
            textSize = 12f
            setTextColor(Color.parseColor("#64748B"))
            setPadding(0, 6, 0, 8)
            gravity = Gravity.CENTER
        }
        btnGuardarQrDeYape = crearBotonPrimario(this, "Guardar mi QR de Yape 💾") {
            guardarQrSeleccionado("YAPE")
        }.apply { visibility = View.GONE }

        val btnAdjuntarImgQRPlin = crearBotonSecundario(this, "🩵 Adjuntar Captura de mi QR de PLIN (Galería)") {
            abrirGaleriaParaQR(REQ_SELECCIONAR_IMAGEN_QR_PLIN)
        }
        txtPreviaQrPlinDetectado = TextView(this).apply {
            text = "Sube la foto o captura de tu QR de Plin (Interbank, BBVA, Scotiabank, etc.)."
            textSize = 12f
            setTextColor(Color.parseColor("#64748B"))
            setPadding(0, 6, 0, 8)
            gravity = Gravity.CENTER
        }
        btnGuardarQrDePlin = crearBotonPrimario(this, "Guardar mi QR de Plin 💾") {
            guardarQrSeleccionado("PLIN")
        }.apply {
            background = crearBordeRedondo("#0284C7", "#0369A1", 18f)
            visibility = View.GONE
        }

        layoutAccionAdjuntarQr.addView(btnAdjuntarImgQR)
        layoutAccionAdjuntarQr.addView(txtPreviaQrDetectado)
        layoutAccionAdjuntarQr.addView(btnGuardarQrDeYape)
        layoutAccionAdjuntarQr.addView(btnAdjuntarImgQRPlin)
        layoutAccionAdjuntarQr.addView(txtPreviaQrPlinDetectado)
        layoutAccionAdjuntarQr.addView(btnGuardarQrDePlin)

        layoutEstadoQrGuardado = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL; visibility = View.GONE }
        txtEstadoQrGuardado = TextView(this).apply {
            textSize = 13.5f
            setTypeface(null, Typeface.BOLD)
            setTextColor(Color.parseColor("#15803D"))
            background = crearBordeRedondo(if (esModoOscuro) "#064E3B" else "#ECFDF5", "#10B981", 16f)
            setPadding(22, 18, 22, 18)
            gravity = Gravity.CENTER
        }
        val btnCambiarQR = crearBotonSecundario(this, "🔄 Subir o Actualizar Captura de QR Yape / Plin") {
            layoutAccionAdjuntarQr.visibility = View.VISIBLE
        }
        layoutEstadoQrGuardado.addView(txtEstadoQrGuardado)
        layoutEstadoQrGuardado.addView(btnCambiarQR)

        layoutContenedorQR.addView(layoutEstadoQrGuardado)
        layoutContenedorQR.addView(layoutAccionAdjuntarQr)
        cardQRTab.addView(layoutContenedorQR)
        tabCajeros.addView(cardQRTab)

        renderizarVistaQR()

        // TAB 3: AJUSTES
        tabConfiguracion = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL; visibility = View.GONE }
        val cardCfg = crearTarjetaFintech(this)
        val rowBdg = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL }
        badgeLectorStatus = crearPildoraEstado("Lector Yape/Plin") { mostrarDivulgacionProminenteNotificaciones() }
        badgeBateriaStatus = crearPildoraEstado("Segundo Plano 24/7") { solicitarSinRestriccionesBateria() }
        badgeNotifStatus = crearPildoraEstado("Alertas de Cobro") { if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) requestPermissions(arrayOf(Manifest.permission.POST_NOTIFICATIONS), 101) }
        badgeMarcaStatus = crearPildoraEstado("Inicio Segundo Plano (${obtenerNombreMarcaDetectada()})") { abrirAjusteSegundoPlanoMultimarca() }
        rowBdg.addView(badgeLectorStatus); rowBdg.addView(badgeBateriaStatus); rowBdg.addView(badgeNotifStatus); rowBdg.addView(badgeMarcaStatus)
        btnModoOscuroAjustes = crearBotonSecundario(this, if (esModoOscuro) "☀️ Cambiar a Modo Claro" else "🌙 Cambiar a Modo Oscuro") {
            esModoOscuro = !esModoOscuro
            prefs.edit().putBoolean("modo_oscuro", esModoOscuro).putInt("restaurar_pestaña", 3).apply()
            recreate()
        }
        btnLetraGrandeAjustes = crearBotonSecundario(
            this,
            if (esLetraGrande) "🔤 Volver a Letra Normal" else "👓 Activar Modo Letra Grande (Adulto Mayor / Vista Cansada)"
        ) {
            esLetraGrande = !esLetraGrande
            prefs.edit().putBoolean("modo_letra_grande", esLetraGrande).putInt("restaurar_pestaña", 3).apply()
            Toast.makeText(
                this@MainActivity,
                if (esLetraGrande) "👓 Modo Letra Grande activado" else "🔤 Letra normal activada",
                Toast.LENGTH_SHORT
            ).show()
            recreate()
        }
        val btnPinD = crearBotonPrimario(this, "🔑 Cambiar mi PIN de Dueño") { dialogCambiarPin(prefs) }
        val btnSheet = crearBotonPrimario(this, "📊 Abrir Registro en Google Sheets") {
            val u = prefs.getString("sheet_url_cliente", "") ?: ""
            if (u.isNotEmpty()) startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(u)))
        }
        val switchDecirNombreVoz = Switch(this).apply {
            text = "🗣️ Decir nombre del cliente que pagó por voz"
            textSize = 13f
            setTypeface(null, Typeface.BOLD)
            setTextColor(Color.parseColor(if (esModoOscuro) "#F8FAFC" else "#0F172A"))
            isChecked = prefs.getBoolean("decir_nombre_voz", true)
            setPadding(12, 14, 12, 14)
            setOnCheckedChangeListener { _, isChecked ->
                prefs.edit().putBoolean("decir_nombre_voz", isChecked).apply()
            }
        }
        val btnTestSound = crearBotonSecundario(this, "🔊 Probar Sonido de Caja") { probarAudioCaja() }
        val btnSimularCobroDemo = crearBotonSecundario(this, "🧪 Simular Cobro de Prueba (S/ 10.00 - Demo)") {
            simularCobroDemostracionCaja()
        }
        val btnWspHelp = crearBotonSecundario(this, "💬 Soporte por WhatsApp") {
            val cod = prefs.getString("codigo_tienda", ""); val nom = prefs.getString("nombre_tienda", "")
            startActivity(Intent(Intent.ACTION_VIEW, Uri.parse("https://api.whatsapp.com/send?phone=$NUMERO_SOPORTE_WSP&text=" + Uri.encode("Hola Soporte NotiAlDía, negocio $nom ($cod)"))))
        }
        val btnPolitica = Button(this).apply {
            text = "📄 Política de Privacidad y Seguridad"; setTextColor(Color.parseColor("#2563EB")); setBackgroundColor(Color.TRANSPARENT); textSize = 13f; isAllCaps = false; setOnClickListener { startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(URL_POLITICA_PRIVACIDAD))) }
        }
        val btnEliminarCuenta = Button(this).apply {
            text = "🗑️ Eliminar mi Cuenta y Datos del Negocio"
            setTextColor(Color.parseColor("#B91C1C"))
            setBackgroundColor(Color.TRANSPARENT)
            textSize = 12.5f
            isAllCaps = false
            setTypeface(null, Typeface.BOLD)
            setOnClickListener { confirmarEliminacionDeCuenta(prefs) }
        }
        val btnLogout = Button(this).apply {
            text = "CERRAR SESIÓN"; setTextColor(Color.parseColor("#DC2626")); setBackgroundColor(Color.TRANSPARENT); textSize = 14f; setTypeface(null, Typeface.BOLD)
            setOnClickListener { jobSincronizador?.cancel(); prefs.edit().putBoolean("cajero_logueado", false).apply(); mostrarSeccion(layoutPortada) }
        }
        val txtAvisoLegalAjustes = TextView(this).apply {
            text = "ℹ️ NotiAlDía: Voz para Yape y Plin es una utilidad independiente de lectura por voz de notificaciones para comercios. No procesa pagos bancarios ni está afiliada oficialmente a BCP (Yape) ni Plin."
            textSize = 11f
            setTextColor(Color.parseColor("#64748B"))
            gravity = Gravity.CENTER
            setPadding(8, 10, 8, 4)
        }
        cardCfg.addView(TextView(this).apply { text = "ESTADO DEL SISTEMA"; textSize = 15f; setTypeface(null, Typeface.BOLD); setTextColor(Color.parseColor(COLOR_PRIMARY)) })
        cardCfg.addView(rowBdg); cardCfg.addView(switchDecirNombreVoz); cardCfg.addView(btnLetraGrandeAjustes); cardCfg.addView(btnModoOscuroAjustes); cardCfg.addView(btnPinD); cardCfg.addView(btnSheet); cardCfg.addView(btnTestSound); cardCfg.addView(btnSimularCobroDemo); cardCfg.addView(btnWspHelp); cardCfg.addView(btnPolitica); cardCfg.addView(btnEliminarCuenta); cardCfg.addView(btnLogout); cardCfg.addView(txtAvisoLegalAjustes)
        tabConfiguracion.addView(cardCfg)

        containerTabs.addView(tabCajaPOS); containerTabs.addView(tabCajeros); containerTabs.addView(tabConfiguracion)

        // DOCK INFERIOR FLOTANTE
        barraNavegacionInferior = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            background = crearBordeRedondo(if (esModoOscuro) "#1E293B" else "#FFFFFF", if (esModoOscuro) "#334155" else "#E2E8F0", 24f)
            elevation = dpF(10f)
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
                outlineSpotShadowColor = Color.parseColor("#290F172A")
                outlineAmbientShadowColor = Color.parseColor("#140F172A")
            }
            setPadding(dp(8), dp(8), dp(8), dp(8))
            layoutParams = RelativeLayout.LayoutParams(RelativeLayout.LayoutParams.MATCH_PARENT, RelativeLayout.LayoutParams.WRAP_CONTENT).apply {
                addRule(RelativeLayout.ALIGN_PARENT_BOTTOM); setMargins(dp(14), 0, dp(14), dp(12))
            }
        }
        btnNavCaja = Button(this).apply {
            text = "Cobro"; textSize = 12.5f; isAllCaps = false; setTypeface(Typeface.create("sans-serif-medium", Typeface.BOLD))
            minHeight = dp(46); minimumHeight = dp(46)
            setPadding(dp(10), dp(8), dp(10), dp(8))
            layoutParams = LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f).apply { setMargins(dp(2), 0, dp(2), 0) }
            aplicarEfectoPresion(this)
            setOnClickListener { seleccionarPestaña(1) }
        }
        btnNavCajeros = Button(this).apply {
            text = "Cajeros"; textSize = 12.5f; isAllCaps = false; setTypeface(Typeface.create("sans-serif-medium", Typeface.BOLD))
            minHeight = dp(46); minimumHeight = dp(46)
            setPadding(dp(10), dp(8), dp(10), dp(8))
            layoutParams = LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f).apply { setMargins(dp(2), 0, dp(2), 0) }
            aplicarEfectoPresion(this)
            setOnClickListener { seleccionarPestaña(2) }
        }
        btnNavConfig = Button(this).apply {
            text = "Ajustes"; textSize = 12.5f; isAllCaps = false; setTypeface(Typeface.create("sans-serif-medium", Typeface.BOLD))
            minHeight = dp(46); minimumHeight = dp(46)
            setPadding(dp(10), dp(8), dp(10), dp(8))
            layoutParams = LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f).apply { setMargins(dp(2), 0, dp(2), 0) }
            aplicarEfectoPresion(this)
            setOnClickListener { seleccionarPestaña(3) }
        }
        barraNavegacionInferior.addView(btnNavCaja); barraNavegacionInferior.addView(btnNavCajeros); barraNavegacionInferior.addView(btnNavConfig)

        layoutAppPrincipal.addView(scrollPrincipal)
        layoutAppPrincipal.addView(barraNavegacionInferior)

        containerOnboarding.addView(layoutPortada); containerOnboarding.addView(layoutRegistroDueño); containerOnboarding.addView(layoutLoginDueño)
        containerOnboarding.addView(layoutLoginCajero); containerOnboarding.addView(layoutBienvenida); containerOnboarding.addView(layoutPermiso1Lector)
        containerOnboarding.addView(layoutPermiso2Alertas); containerOnboarding.addView(layoutPermiso3Bateria)

        val rootVertical = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL }
        rootVertical.addView(bannerSinInternet); rootVertical.addView(scrollOnboarding); rootVertical.addView(layoutAppPrincipal)
        rootLayout.addView(rootVertical)
        setContentView(rootLayout)

        val codG = prefs.getString("codigo_tienda", "") ?: ""
        if (codG.isNotEmpty()) FirebaseMessaging.getInstance().subscribeToTopic("tienda_" + codG.replace(Regex("[^a-zA-Z0-9-_.~%]"), "_"))

        val pRest = prefs.getInt("restaurar_pestaña", 0)
        if (pRest > 0) {
            prefs.edit().remove("restaurar_pestaña").apply()
            val eraCajero = prefs.getBoolean("cajero_logueado", false)
            esSesionDueño = !eraCajero
            if (eraCajero) {
                timestampInicioTurnoCajero = prefs.getLong("cajero_inicio_turno_ms", 0L)
                horaInicioTurnoStr = prefs.getString("cajero_hora_inicio", "") ?: ""
                fechaInicioTurnoStr = prefs.getString("cajero_fecha_inicio", "") ?: ""
            }
            entrarDirectoAlSistema()
            seleccionarPestaña(if (eraCajero) 1 else pRest)
        } else if (prefs.getBoolean("cajero_logueado", false)) {
            esSesionDueño = false
            timestampInicioTurnoCajero = prefs.getLong("cajero_inicio_turno_ms", 0L)
            horaInicioTurnoStr = prefs.getString("cajero_hora_inicio", "") ?: ""
            fechaInicioTurnoStr = prefs.getString("cajero_fecha_inicio", "") ?: ""
            entrarDirectoAlSistema()
        } else {
            mostrarSeccion(layoutPortada)
        }
    }

    private fun crearPildoraEstado(nombre: String, onClick: () -> Unit) = TextView(this).apply {
        textSize = 12.5f
        setTypeface(Typeface.create("sans-serif-medium", Typeface.BOLD))
        setPadding(dp(14), dp(11), dp(14), dp(11))
        layoutParams = LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT).apply { setMargins(0, dp(4), 0, dp(4)) }
        aplicarEfectoPresion(this)
        setOnClickListener { onClick() }
    }

    private fun mostrarOpcionesDueñoDialog() {
        AlertDialog.Builder(this).setTitle("Acceso de Dueño 👑")
            .setItems(arrayOf("✨ Registrar Nuevo Negocio", "🔑 Ya tengo cuenta (Iniciar Sesión)")) { _, w ->
                if (w == 0) mostrarSeccion(layoutRegistroDueño) else mostrarSeccion(layoutLoginDueño)
            }.setNegativeButton("Cancelar", null).show()
    }

    private fun mostrarSeccion(v: View) {
        layoutPortada.visibility = View.GONE; layoutRegistroDueño.visibility = View.GONE; layoutLoginDueño.visibility = View.GONE
        layoutLoginCajero.visibility = View.GONE; layoutBienvenida.visibility = View.GONE; layoutPermiso1Lector.visibility = View.GONE
        layoutPermiso2Alertas.visibility = View.GONE; layoutPermiso3Bateria.visibility = View.GONE; layoutAppPrincipal.visibility = View.GONE
        v.visibility = View.VISIBLE
    }

    private fun verificarAsistentePermisosOEntrar() {
        val prefs = getSharedPreferences("YapePrefs", Context.MODE_PRIVATE)
        if (!esSesionDueño) {
            // Al Cajero NUNCA se le pide permiso de leer notificaciones de su celular (para no leer su Yape personal)
            entrarDirectoAlSistema()
            return
        }
        if (prefs.getBoolean("asistente_permisos_listo", false)) entrarDirectoAlSistema()
        else mostrarSeccion(layoutPermiso1Lector)
    }

    private fun ejecutarLoginCajeroConControlDeSesion(
        prefs: android.content.SharedPreferences,
        cod: String,
        caj: String,
        pin: String,
        forzarTraslado: Boolean
    ) {
        if (procesandoLoginCajero) return
        procesandoLoginCajero = true
        val nuevoTokenSesion = "SES-" + Build.MODEL.replace(" ", "").take(6).uppercase(Locale.ROOT) + "-" + (10000..99999).random()
        CoroutineScope(Dispatchers.IO).launch {
            try {
                val json = JSONObject().apply {
                    put("accion", "login_cajero")
                    put("codigoTienda", cod)
                    put("nombreCajero", caj)
                    put("pinCajero", pin)
                    put("sesionToken", nuevoTokenSesion)
                    put("modeloCelular", Build.MODEL)
                    put("forzarSesion", forzarTraslado)
                }
                val body = json.toString().toRequestBody("application/json; charset=utf-8".toMediaType())
                val req = Request.Builder().url(SERVIDOR_URL).post(body).build()
                val res = client.newCall(req).execute()
                val resJson = JSONObject(res.body?.string() ?: "")
                res.close()

                val status = resJson.optString("status")
                if (status == "sesion_activa_otro_celular" && !forzarTraslado) {
                    val equipoAnterior = resJson.optString("equipoActivo", "otro celular")
                    runOnUiThread {
                        procesandoLoginCajero = false
                        AlertDialog.Builder(this@MainActivity)
                            .setTitle("⚠️ Cajero ya abierto en otro celular")
                            .setMessage("El cajero '$caj' ya tiene un turno abierto en $equipoAnterior.\n\nPor seguridad no se permite usar el mismo cajero en 2 celulares al mismo tiempo.\n\n¿Deseas trasladar el turno a este celular y cerrar automáticamente el anterior?")
                            .setPositiveButton("Sí, abrir aquí y cerrar el otro") { _, _ ->
                                ejecutarLoginCajeroConControlDeSesion(prefs, cod, caj, pin, forzarTraslado = true)
                            }
                            .setNegativeButton("Cancelar", null)
                            .show()
                    }
                    return@launch
                }

                if (status == "exito") {
                    val topic = "tienda_" + cod.replace(Regex("[^a-zA-Z0-9-_.~%]"), "_")
                    FirebaseMessaging.getInstance().subscribeToTopic(topic)
                    val nowMs = System.currentTimeMillis()
                    val hora = SimpleDateFormat("HH:mm", Locale.getDefault()).format(Date(nowMs))
                    val fecha = SimpleDateFormat("dd/MM/yyyy", Locale.getDefault()).format(Date(nowMs))
                    val qrRemotoRaw = resJson.optString("qrBase", "")
                    val partesQr = qrRemotoRaw.split("|||")
                    val qrYapeRemoto = partesQr.getOrNull(0) ?: ""
                    val qrPlinRemoto = partesQr.getOrNull(1) ?: ""
                    val editor = prefs.edit()
                        .putString("codigo_tienda", cod)
                        .putString("nombre_tienda", resJson.optString("nombreNegocio", cod))
                        .putString("cajero_activo", caj)
                        .putString("sesion_token_cajero", nuevoTokenSesion)
                        .putLong("cajero_inicio_turno_ms", nowMs)
                        .putString("cajero_hora_inicio", hora)
                        .putString("cajero_fecha_inicio", fecha)
                        .putBoolean("cajero_logueado", true)
                        .putBoolean("es_celular_dueño_receptor", false)
                    if (qrYapeRemoto.isNotEmpty()) editor.putString("qr_base_yape", qrYapeRemoto)
                    if (qrPlinRemoto.isNotEmpty()) editor.putString("qr_base_plin", qrPlinRemoto)
                    editor.commit()
                    runOnUiThread {
                        procesandoLoginCajero = false
                        timestampInicioTurnoCajero = nowMs
                        horaInicioTurnoStr = hora
                        fechaInicioTurnoStr = fecha
                        esSesionDueño = false
                        verificarAsistentePermisosOEntrar()
                    }
                } else {
                    runOnUiThread {
                        procesandoLoginCajero = false
                        Toast.makeText(this@MainActivity, resJson.optString("mensaje", "No se pudo iniciar sesión"), Toast.LENGTH_SHORT).show()
                    }
                }
            } catch (e: Exception) {
                runOnUiThread {
                    procesandoLoginCajero = false
                    Toast.makeText(this@MainActivity, "Error de conexión. Intenta nuevamente.", Toast.LENGTH_SHORT).show()
                }
            }
        }
    }

    private fun entrarDirectoAlSistema() {
        val prefs = getSharedPreferences("YapePrefs", Context.MODE_PRIVATE)
        val nom = prefs.getString("nombre_tienda", "Mi Tienda")
        val caj = prefs.getString("cajero_activo", if (esSesionDueño) "Dueño (Admin)" else "Cajero")
        txtInfoCajero.text = if (esSesionDueño) "🏪 $nom | 👑 Dueño" else "🏪 $nom | 👤 $caj ($horaInicioTurnoStr)"
        cardFiltroFechas.visibility = if (esSesionDueño) View.VISIBLE else View.GONE
        codigoTiendaOculto = true
        actualizarVistaCodigoTienda(prefs)
        actualizarBotonesModoFrase(prefs)
        btnNavCajeros.visibility = if (esSesionDueño) View.VISIBLE else View.GONE
        btnNavConfig.visibility = if (esSesionDueño) View.VISIBLE else View.GONE
        mostrarSeccion(layoutAppPrincipal)
        seleccionarPestaña(1)
        iniciarSincronizador()
        recargarListaCajeros(prefs)
        renderizarVistaQR()
        verificarYMostrarOptimizaciones(alEntrar = true)
    }

    private fun actualizarBotonesModoFrase(prefs: android.content.SharedPreferences) {
        if (!::btnModoFraseMotivadora.isInitialized || !::btnModoFraseBarrio.isInitialized || !::btnModoFraseDirecto.isInitialized) return
        val modo = prefs.getString("modo_frases_voz", "MOTIVADOR") ?: "MOTIVADOR"
        val bgInactivo = crearBordeRedondo(if (esModoOscuro) "#1E293B" else "#FFFFFF", if (esModoOscuro) "#334155" else "#E2E8F0", 14f)
        val txtInactivo = Color.parseColor(if (esModoOscuro) "#CBD5E1" else "#475569")

        btnModoFraseMotivadora.background = crearBordeRedondo(if (esModoOscuro) "#1E293B" else "#FFFFFF", if (esModoOscuro) "#334155" else "#E2E8F0", 14f)
        btnModoFraseMotivadora.setTextColor(txtInactivo)
        btnModoFraseMotivadora.elevation = 0f

        btnModoFraseBarrio.background = bgInactivo
        btnModoFraseBarrio.setTextColor(txtInactivo)
        btnModoFraseBarrio.elevation = 0f

        btnModoFraseDirecto.background = crearBordeRedondo(if (esModoOscuro) "#1E293B" else "#FFFFFF", if (esModoOscuro) "#334155" else "#E2E8F0", 14f)
        btnModoFraseDirecto.setTextColor(txtInactivo)
        btnModoFraseDirecto.elevation = 0f

        when {
            modo.equals("BARRIO", ignoreCase = true) -> {
                btnModoFraseBarrio.background = crearDegradadoRedondo("#F59E0B", "#D97706", "#B45309", 14f, 0f)
                btnModoFraseBarrio.setTextColor(Color.WHITE)
                btnModoFraseBarrio.elevation = dpF(3f)
            }
            modo.equals("DIRECTO", ignoreCase = true) -> {
                btnModoFraseDirecto.background = crearDegradadoRedondo("#10B981", "#059669", "#047857", 14f, 0f)
                btnModoFraseDirecto.setTextColor(Color.WHITE)
                btnModoFraseDirecto.elevation = dpF(3f)
            }
            else -> {
                btnModoFraseMotivadora.background = crearDegradadoRedondo("#7A2491", "#561666", "#561666", 14f, 0f)
                btnModoFraseMotivadora.setTextColor(Color.WHITE)
                btnModoFraseMotivadora.elevation = dpF(3f)
            }
        }
        aplicarEfectoPresion(btnModoFraseMotivadora)
        aplicarEfectoPresion(btnModoFraseBarrio)
        aplicarEfectoPresion(btnModoFraseDirecto)
    }

    private fun actualizarVistaCodigoTienda(prefs: android.content.SharedPreferences) {
        val cod = prefs.getString("codigo_tienda", "") ?: ""
        if (codigoTiendaOculto) {
            txtBannerCodigoCajeros.text = "🔑 ••••••••"
            if (::btnToggleVerCodigoTienda.isInitialized) {
                btnToggleVerCodigoTienda.text = "👁️ Mostrar"
            }
        } else {
            txtBannerCodigoCajeros.text = "🔑 $cod"
            if (::btnToggleVerCodigoTienda.isInitialized) {
                btnToggleVerCodigoTienda.text = "🙈 Ocultar"
            }
        }
    }

    private fun alternarQrMostrador(tipo: String, prefs: android.content.SharedPreferences) {
        if (imgQrPOS.visibility == View.VISIBLE && qrMostradorActivoTipo == tipo) {
            imgQrPOS.visibility = View.GONE
            txtMontoQrPOS.visibility = View.GONE
            qrMostradorActivoTipo = ""
            btnMostrarQrYapePOS.text = "💜 MOSTRAR QR YAPE"
            btnMostrarQrPlinPOS.text = "🩵 MOSTRAR QR PLIN"
            return
        }

        val nomTienda = prefs.getString("nombre_tienda", "Mi Negocio") ?: "Mi Negocio"
        val claveQr = if (tipo == "PLIN") "qr_base_plin" else "qr_base_yape"
        val claveImgBase64 = if (tipo == "PLIN") "qr_img_base64_plin" else "qr_img_base64_yape"
        val qrTexto = prefs.getString(claveQr, "") ?: ""
        val imgBase64 = prefs.getString(claveImgBase64, "") ?: ""

        var bmp: Bitmap? = null
        if (qrTexto.isNotEmpty()) {
            bmp = generarBitmapQr(qrTexto, 520, 520)
        }
        if (bmp == null) {
            bmp = cargarBitmapQrInterno(tipo)
        }
        if (bmp == null && imgBase64.isNotEmpty()) {
            bmp = decodificarBase64ABitmap(imgBase64)
        }

        if (bmp == null) {
            val etiq = if (tipo == "PLIN") "Plin 🩵" else "Yape 💜"
            Toast.makeText(
                this,
                "Primero sube la captura de tu QR de $etiq en la pestaña Cajeros",
                Toast.LENGTH_LONG
            ).show()
            return
        }

        qrMostradorActivoTipo = tipo
        imgQrPOS.setImageBitmap(bmp)
        imgQrPOS.visibility = View.VISIBLE
        txtMontoQrPOS.text = if (tipo == "PLIN") {
            "🏪 $nomTienda • 🩵 QR OFICIAL PLIN\n📲 Escanea con Plin o Yape y digita el monto"
        } else {
            "🏪 $nomTienda • 💜 QR OFICIAL YAPE\n📲 Escanea con Yape o Plin y digita el monto"
        }
        txtMontoQrPOS.setTextColor(Color.parseColor(if (tipo == "PLIN") "#0284C7" else COLOR_PRIMARY))
        txtMontoQrPOS.visibility = View.VISIBLE

        btnMostrarQrYapePOS.text = if (tipo == "YAPE") "🙈 OCULTAR QR YAPE" else "💜 MOSTRAR QR YAPE"
        btnMostrarQrPlinPOS.text = if (tipo == "PLIN") "🙈 OCULTAR QR PLIN" else "🩵 MOSTRAR QR PLIN"
    }

    private fun seleccionarPestaña(p: Int) {
        tabCajaPOS.visibility = if (p == 1) View.VISIBLE else View.GONE
        tabCajeros.visibility = if (p == 2) View.VISIBLE else View.GONE
        tabConfiguracion.visibility = if (p == 3) View.VISIBLE else View.GONE
        val cInactHex = if (esModoOscuro) "#1E293B" else "#FFFFFF"
        val cInactTxt = if (esModoOscuro) "#94A3B8" else "#64748B"

        btnNavCaja.background = if (p == 1) crearDegradadoRedondo("#7A2491", "#561666", "#561666", 18f, 0f) else crearBordeRedondo(cInactHex, cInactHex, 18f)
        btnNavCaja.setTextColor(if (p == 1) Color.WHITE else Color.parseColor(cInactTxt))
        aplicarIconoVectorialIzquierda(btnNavCaja, R.drawable.ic_nav_pos, if (p == 1) "#FFFFFF" else cInactTxt, 17)

        btnNavCajeros.background = if (p == 2) crearDegradadoRedondo("#7A2491", "#561666", "#561666", 18f, 0f) else crearBordeRedondo(cInactHex, cInactHex, 18f)
        btnNavCajeros.setTextColor(if (p == 2) Color.WHITE else Color.parseColor(cInactTxt))
        aplicarIconoVectorialIzquierda(btnNavCajeros, R.drawable.ic_nav_users, if (p == 2) "#FFFFFF" else cInactTxt, 17)

        btnNavConfig.background = if (p == 3) crearDegradadoRedondo("#7A2491", "#561666", "#561666", 18f, 0f) else crearBordeRedondo(cInactHex, cInactHex, 18f)
        btnNavConfig.setTextColor(if (p == 3) Color.WHITE else Color.parseColor(cInactTxt))
        aplicarIconoVectorialIzquierda(btnNavConfig, R.drawable.ic_nav_settings, if (p == 3) "#FFFFFF" else cInactTxt, 17)
        if (p == 3) actualizarDiagnosticoAjustes()
    }

    private fun actualizarDiagnosticoAjustes() {
        val tLector = Settings.Secure.getString(contentResolver, "enabled_notification_listeners")?.contains(packageName) == true
        badgeLectorStatus.text = "• Lector Yape/Plin: " + if (tLector) "🟢 ACTIVO" else "🔴 DESACTIVADO (Toca)"
        badgeLectorStatus.setTextColor(Color.parseColor(if (tLector) (if (esModoOscuro) "#6EE7B7" else "#15803D") else (if (esModoOscuro) "#FCA5A5" else "#DC2626")))
        badgeLectorStatus.background = crearBordeRedondo(if (tLector) (if (esModoOscuro) "#064E3B" else "#ECFDF5") else (if (esModoOscuro) "#450A0A" else "#FEF2F2"), if (tLector) (if (esModoOscuro) "#059669" else "#A7F3D0") else (if (esModoOscuro) "#B91C1C" else "#FCA5A5"), 12f)

        val pm = getSystemService(Context.POWER_SERVICE) as PowerManager
        val tBat = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) pm.isIgnoringBatteryOptimizations(packageName) else true
        badgeBateriaStatus.text = "• Segundo Plano: " + if (tBat) "🟢 ACTIVO" else "🔴 DESACTIVADO (Toca)"
        badgeBateriaStatus.setTextColor(Color.parseColor(if (tBat) (if (esModoOscuro) "#6EE7B7" else "#15803D") else (if (esModoOscuro) "#FCA5A5" else "#DC2626")))
        badgeBateriaStatus.background = crearBordeRedondo(if (tBat) (if (esModoOscuro) "#064E3B" else "#ECFDF5") else (if (esModoOscuro) "#450A0A" else "#FEF2F2"), if (tBat) (if (esModoOscuro) "#059669" else "#A7F3D0") else (if (esModoOscuro) "#B91C1C" else "#FCA5A5"), 12f)

        val tNot = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS) == PackageManager.PERMISSION_GRANTED else true
        badgeNotifStatus.text = "• Alertas en Pantalla: " + if (tNot) "🟢 ACTIVO" else "🔴 DESACTIVADO (Toca)"
        badgeNotifStatus.setTextColor(Color.parseColor(if (tNot) (if (esModoOscuro) "#6EE7B7" else "#15803D") else (if (esModoOscuro) "#FCA5A5" else "#DC2626")))
        badgeNotifStatus.background = crearBordeRedondo(if (tNot) (if (esModoOscuro) "#064E3B" else "#ECFDF5") else (if (esModoOscuro) "#450A0A" else "#FEF2F2"), if (tNot) (if (esModoOscuro) "#059669" else "#A7F3D0") else (if (esModoOscuro) "#B91C1C" else "#FCA5A5"), 12f)

        if (::badgeMarcaStatus.isInitialized) {
            badgeMarcaStatus.text = "• Inicio Automático (${obtenerNombreMarcaDetectada()}): 🛡️ Configurar"
            badgeMarcaStatus.setTextColor(Color.parseColor(if (esModoOscuro) "#FDE68A" else "#B45309"))
            badgeMarcaStatus.background = crearBordeRedondo(if (esModoOscuro) "#451A03" else "#FFFBEB", if (esModoOscuro) "#D97706" else "#FDE68A", 12f)
        }
    }

    private fun actualizarVistaSaldo() {
        txtTotalHoyCaja.text = if (saldoOculto) "S/ ••••••" else String.format(Locale.US, "S/ %.2f", totalVentasFiltradas)
        txtDesgloseYapePlin.text = if (saldoOculto) {
            "💜 Yape: S/ ••••   |   🩵 Plin: S/ ••••   |   📋 $cantidadVentasFiltradas cobros"
        } else {
            String.format(
                Locale.US,
                "💜 Yape: S/ %.2f   |   🩵 Plin: S/ %.2f   |   📋 %d cobros",
                totalYapeFiltrado,
                totalPlinFiltrado,
                cantidadVentasFiltradas
            )
        }
        if (::barraProgresoYapeSegment.isInitialized && ::barraProgresoPlinSegment.isInitialized) {
            val sumaVisual = totalYapeFiltrado + totalPlinFiltrado
            val pesoYape = if (saldoOculto || sumaVisual <= 0.0) 50f else ((totalYapeFiltrado / sumaVisual) * 100.0).toFloat().coerceIn(0f, 100f)
            val pesoPlin = (100f - pesoYape).coerceIn(0f, 100f)
            (barraProgresoYapeSegment.layoutParams as LinearLayout.LayoutParams).weight = pesoYape
            (barraProgresoPlinSegment.layoutParams as LinearLayout.LayoutParams).weight = pesoPlin
            barraProgresoYapeSegment.requestLayout()
            barraProgresoPlinSegment.requestLayout()
        }
        btnOcultarSaldo.text = if (saldoOculto) "👁️‍🗨️" else "👁️"
    }

    private fun verificarConexionInternet(): Boolean {
        val cm = getSystemService(Context.CONNECTIVITY_SERVICE) as ConnectivityManager
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            val cap = cm.getNetworkCapabilities(cm.activeNetwork ?: return false) ?: return false
            return cap.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET)
        }
        @Suppress("DEPRECATION")
        return cm.activeNetworkInfo?.isConnected ?: false
    }

    private fun probarAudioCaja() {
        CoroutineScope(Dispatchers.Default).launch {
            try {
                val am = getSystemService(Context.AUDIO_SERVICE) as AudioManager
                am.setStreamVolume(AudioManager.STREAM_MUSIC, am.getStreamMaxVolume(AudioManager.STREAM_MUSIC), 0)
                val tg = ToneGenerator(AudioManager.STREAM_MUSIC, 100)
                tg.startTone(ToneGenerator.TONE_PROP_BEEP2, 180)
                delay(220); tg.release()
            } catch (e: Exception) {}
            if (vozLista && motorVozCajero != null) {
                motorVozCajero?.speak("Prueba de audio correcta. NotiAlDía lista para cobrar.", TextToSpeech.QUEUE_FLUSH, null, "TEST_TTS")
            }
        }
    }

    private fun simularCobroDemostracionCaja() {
        val prefs = getSharedPreferences("YapePrefs", Context.MODE_PRIVATE)
        val cod = prefs.getString("codigo_tienda", "DEMO-100") ?: "DEMO-100"
        val ahora = Date()
        val fechaStr = SimpleDateFormat("dd/MM/yyyy", Locale.getDefault()).format(ahora)
        val horaStr = SimpleDateFormat("HH:mm", Locale.getDefault()).format(ahora)
        val ts = System.currentTimeMillis()
        val nombreDemo = "Cliente Demo (Yape)"
        val montoDemo = "10.00"

        try {
            val dbHelper = OfflineDatabaseHelper(this)
            dbHelper.insertarCobroLocal(
                codigoTienda = cod,
                nombre = nombreDemo,
                monto = montoDemo,
                metodo = "Yape",
                cajero = "Caja Principal",
                fecha = fechaStr,
                hora = horaStr,
                timestamp = ts,
                sincronizado = true
            )
            prefs.edit()
                .putString("ultimo_cobro_resumen", "$nombreDemo|$montoDemo|Yape|$horaStr")
                .putLong("ultimo_cobro_local_ms", ts)
                .apply()
            val localArr = dbHelper.obtenerHistorialComoJsonArray(50)
            actualizarListaCaja(localArr)
        } catch (e: Exception) {}

        reproducirTimbreYVozLocal(
            monto = montoDemo,
            nombreCliente = "Cliente Demo",
            decirNombre = prefs.getBoolean("decir_nombre_voz", true),
            montoRecibido = 10.0
        )
        seleccionarPestaña(1)
        Toast.makeText(this, "🧪 Cobro de prueba (S/ 10.00) anunciado y registrado en Caja", Toast.LENGTH_LONG).show()
    }

    private fun confirmarEliminacionDeCuenta(prefs: android.content.SharedPreferences) {
        val nom = prefs.getString("nombre_tienda", "Mi Negocio") ?: "Mi Negocio"
        val cor = prefs.getString("correo_tienda", "") ?: ""
        val cod = prefs.getString("codigo_tienda", "") ?: ""

        AlertDialog.Builder(this)
            .setTitle("🗑️ Eliminar Cuenta y Datos")
            .setMessage("¿Estás seguro de eliminar permanentemente la cuenta del negocio '$nom' ($cor) y borrar todos los datos locales de este dispositivo?\n\nEsta acción es inmediata e irreversible.")
            .setPositiveButton("Sí, Eliminar Permanentemente") { _, _ ->
                jobSincronizador?.cancel()
                CoroutineScope(Dispatchers.IO).launch {
                    try {
                        if (cod.isNotEmpty() || cor.isNotEmpty()) {
                            val json = JSONObject().apply {
                                put("accion", "eliminar_cuenta")
                                put("codigoTienda", cod)
                                put("correo", cor)
                            }
                            val b = json.toString().toRequestBody("application/json; charset=utf-8".toMediaType())
                            client.newCall(Request.Builder().url(SERVIDOR_URL).post(b).build()).execute().close()
                        }
                    } catch (e: Exception) {}
                }
                try {
                    if (cod.isNotEmpty()) {
                        val topic = "tienda_" + cod.replace(Regex("[^a-zA-Z0-9-_.~%]"), "_")
                        FirebaseMessaging.getInstance().unsubscribeFromTopic(topic)
                    }
                    OfflineDatabaseHelper(this).limpiarTodoLocal()
                } catch (e: Exception) {}

                prefs.edit().clear().apply()
                esSesionDueño = false
                mostrarSeccion(layoutPortada)
                Toast.makeText(this, "✅ Tu cuenta y todos los datos asociados han sido eliminados.", Toast.LENGTH_LONG).show()
            }
            .setNegativeButton("Cancelar", null)
            .show()
    }

    private fun confirmarCierreDeTurno() {
        val prefs = getSharedPreferences("YapePrefs", Context.MODE_PRIVATE)
        val caj = prefs.getString("cajero_activo", "Cajero")
        val hCierre = SimpleDateFormat("HH:mm", Locale.getDefault()).format(Date())
        val msg = "📊 ARQUEO DE CAJA:\n\n👤 Cajero: $caj\n⏰ Turno: $horaInicioTurnoStr a $hCierre\n💰 Total: S/ ${String.format(Locale.US, "%.2f", totalVentasFiltradas)}\n📋 Ventas: $cantidadVentasFiltradas cobros\n\n¿Deseas enviar tu cierre por WhatsApp y cerrar sesión?"
        AlertDialog.Builder(this).setTitle("Cierre de Turno 🔒").setMessage(msg)
            .setPositiveButton("Enviar y Salir") { _, _ -> enviarCuadrePorWhatsApp(); cerrarSesionCajaFinal() }
            .setNeutralButton("Solo Salir") { _, _ -> cerrarSesionCajaFinal() }
            .setNegativeButton("Continuar", null).show()
    }

    private fun cerrarSesionCajaFinal() {
        jobSincronizador?.cancel()
        val prefs = getSharedPreferences("YapePrefs", Context.MODE_PRIVATE)
        val cod = prefs.getString("codigo_tienda", "") ?: ""
        val caj = prefs.getString("cajero_activo", "") ?: ""
        val tok = prefs.getString("sesion_token_cajero", "") ?: ""
        if (cod.isNotEmpty() && caj.isNotEmpty()) {
            CoroutineScope(Dispatchers.IO).launch {
                try {
                    val json = JSONObject().apply {
                        put("accion", "cerrar_sesion_cajero")
                        put("codigoTienda", cod)
                        put("nombreCajero", caj)
                        put("sesionToken", tok)
                    }
                    val b = json.toString().toRequestBody("application/json; charset=utf-8".toMediaType())
                    client.newCall(Request.Builder().url(SERVIDOR_URL).post(b).build()).execute().close()
                } catch (e: Exception) {}
            }
        }
        prefs.edit()
            .putBoolean("cajero_logueado", false)
            .remove("sesion_token_cajero")
            .remove("monto_esperado_pos")
            .remove("cajero_orden_pos")
            .apply()
        timestampInicioTurnoCajero = 0L
        mostrarSeccion(layoutPortada)
    }

    private fun enviarCuadrePorWhatsApp() {
        val prefs = getSharedPreferences("YapePrefs", Context.MODE_PRIVATE)
        val nom = prefs.getString("nombre_tienda", "Mi Tienda")
        val caj = prefs.getString("cajero_activo", if (esSesionDueño) "Dueño" else "Cajero")
        val fHoy = SimpleDateFormat("dd/MM/yyyy", Locale.getDefault()).format(Date())
        val hAct = SimpleDateFormat("HH:mm", Locale.getDefault()).format(Date())
        val msg = "📊 *CIERRE DE CAJA - NotiAlDía*\n\n🏪 *Negocio:* $nom\n📅 *Fecha:* $fHoy ($hAct)\n👤 *Responsable:* $caj\n⏰ *Turno:* $horaInicioTurnoStr a $hAct\n💰 *Total:* S/ ${String.format(Locale.US, "%.2f", totalVentasFiltradas)}\n📋 *Operaciones:* $cantidadVentasFiltradas\n\n✅ _Reporte oficial NotiAlDía._"
        startActivity(Intent(Intent.ACTION_VIEW, Uri.parse("https://api.whatsapp.com/send?text=" + Uri.encode(msg))))
    }

    private fun descargarOesAbrirGoogleSheet() {
        val prefs = getSharedPreferences("YapePrefs", Context.MODE_PRIVATE)
        val sheetUrl = (prefs.getString("sheet_url_cliente", "") ?: "").trim()
        if (sheetUrl.isEmpty()) {
            Toast.makeText(this, "Tu hoja de Google Sheets se activa automáticamente con tu cuenta de Dueño.", Toast.LENGTH_LONG).show()
            return
        }

        val urlDescargaXlsx = if (sheetUrl.contains("/edit")) {
            sheetUrl.substringBefore("/edit") + "/export?format=xlsx"
        } else {
            "$sheetUrl/export?format=xlsx"
        }

        AlertDialog.Builder(this)
            .setTitle("📊 Reporte Contable en Google Sheets")
            .setMessage("Elige cómo deseas obtener el registro oficial de ventas de tu negocio:")
            .setPositiveButton("📥 Descargar Excel (.xlsx)") { _, _ ->
                try {
                    startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(urlDescargaXlsx)))
                } catch (e: Exception) {
                    Toast.makeText(this, "No se pudo iniciar la descarga", Toast.LENGTH_SHORT).show()
                }
            }
            .setNeutralButton("🌐 Abrir Google Sheets en Vivo") { _, _ ->
                try {
                    startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(sheetUrl)))
                } catch (e: Exception) {
                    Toast.makeText(this, "No se pudo abrir Google Sheets", Toast.LENGTH_SHORT).show()
                }
            }
            .setNegativeButton("Cancelar", null)
            .show()
    }

    private fun abrirSelectorCalendario() {
        val cal = Calendar.getInstance()
        val listener = DatePickerDialog.OnDateSetListener { _, year, monthOfYear, dayOfMonth ->
            fechaSeleccionadaFiltro = String.format(Locale.US, "%02d/%02d/%04d", dayOfMonth, monthOfYear + 1, year)
            txtTituloPeriodo.text = "📅 Período: $fechaSeleccionadaFiltro"
            consultarCobrosServidorUnaVez()
        }
        val dpd = DatePickerDialog(
            this,
            listener,
            cal.get(Calendar.YEAR),
            cal.get(Calendar.MONTH),
            cal.get(Calendar.DAY_OF_MONTH)
        )
        dpd.show()
    }

    private fun mostrarDivulgacionProminenteNotificaciones() {
        AlertDialog.Builder(this)
            .setTitle("Divulgación de Privacidad y Notificaciones - NotiAlDía 🔔")
            .setMessage("NotiAlDía requiere acceso a las notificaciones para detectar y cantar los cobros de Yape y Plin automáticamente.\n\n• NO lee mensajes privados ni WhatsApp.\n• NO accede a contraseñas ni saldos bancarios.\n• Solo anuncia el cobro por altavoz y actualiza tu caja.\n• Ningún dato personal se comercializa.")
            .setPositiveButton("Aceptar y Configurar") { _, _ ->
                startActivity(Intent(Settings.ACTION_NOTIFICATION_LISTENER_SETTINGS))
            }
            .setNegativeButton("Cancelar", null)
            .show()
    }

    private fun mostrarDialogoAjustesRestringidos() {
        AlertDialog.Builder(this).setTitle("Desbloquear Ajuste Restringido 🛡️")
            .setMessage("1. Toca 'Ir a Ajustes'.\n2. Toca los 3 puntos arriba (⋮).\n3. Selecciona 'Permitir ajustes restringidos' e introduce tu PIN/huella.\n\nRegresa y activa el lector normalmente.")
            .setPositiveButton("Ir a Ajustes") { _, _ ->
                startActivity(Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS).apply { data = Uri.parse("package:$packageName") })
            }.setNegativeButton("Cancelar", null).show()
    }

    private fun obtenerNombreMarcaDetectada(): String {
        val m = (Build.MANUFACTURER + " " + Build.BRAND).uppercase(Locale.ROOT)
        return when {
            m.contains("HONOR") -> "Honor (MagicOS)"
            m.contains("HUAWEI") -> "Huawei (EMUI)"
            m.contains("XIAOMI") || m.contains("REDMI") || m.contains("POCO") -> "Xiaomi / Redmi / POCO"
            m.contains("SAMSUNG") -> "Samsung (One UI)"
            m.contains("OPPO") || m.contains("REALME") -> "OPPO / Realme"
            m.contains("VIVO") -> "Vivo"
            m.contains("INFINIX") || m.contains("TECNO") -> "Infinix / Tecno"
            else -> Build.MANUFACTURER.replaceFirstChar { if (it.isLowerCase()) it.titlecase(Locale.ROOT) else it.toString() }
        }
    }

    private fun abrirAjusteSegundoPlanoMultimarca() {
        val m = (Build.MANUFACTURER + " " + Build.BRAND).uppercase(Locale.ROOT)
        val instrucciones = when {
            m.contains("HONOR") || m.contains("HUAWEI") ->
                "En tu ${obtenerNombreMarcaDetectada()}:\n\n" +
                "1. Busca 'NotiAlDía' en la lista de 'Inicio de aplicaciones'.\n" +
                "2. Desactiva 'Gestionar automáticamente'.\n" +
                "3. Deja ACTIVADOS los 3 interruptores:\n" +
                "   ✅ Inicio automático\n" +
                "   ✅ Inicio secundario\n" +
                "   ✅ Ejecutar en segundo plano\n\n" +
                "Con esto, el altavoz sonará al instante aunque cierres la app."
            m.contains("XIAOMI") || m.contains("REDMI") || m.contains("POCO") ->
                "En tu ${obtenerNombreMarcaDetectada()}:\n\n" +
                "1. Activa 'Inicio automático en segundo plano' para NotiAlDía.\n" +
                "2. En 'Ahorro de batería', selecciona 'Sin restricciones'."
            m.contains("SAMSUNG") ->
                "En tu Samsung:\n\n" +
                "1. Entra a 'Batería' dentro de la info de NotiAlDía.\n" +
                "2. Selecciona 'No restringido' para que nunca entre en suspensión profunda."
            m.contains("OPPO") || m.contains("REALME") || m.contains("VIVO") ->
                "En tu ${obtenerNombreMarcaDetectada()}:\n\n" +
                "1. Entra a 'Uso de batería'.\n" +
                "2. Activa 'Permitir actividad en segundo plano' y 'Permitir inicio automático'."
            else ->
                "En los ajustes de la aplicación:\n\n" +
                "1. Entra a 'Batería' o ' Segundo plano'.\n" +
                "2. Elige 'Sin restricciones' o 'Permitir ejecución en segundo plano'."
        }

        AlertDialog.Builder(this)
            .setTitle("🛡️ Blindaje 24/7 para ${obtenerNombreMarcaDetectada()}")
            .setMessage(instrucciones)
            .setPositiveButton("Abrir Ajuste Ahora ⚙️") { _, _ ->
                lanzarIntentEspecificoDeMarca()
            }
            .setNegativeButton("Cerrar", null)
            .show()
    }

    private fun lanzarIntentEspecificoDeMarca() {
        val intentsPosibles = listOf(
            // Honor MagicOS (Magic 8 Lite, Magic 7 Lite, X8, etc.)
            Intent().setComponent(ComponentName("com.hihonor.systemmanager", "com.hihonor.systemmanager.optimize.process.ProtectActivity")),
            Intent().setComponent(ComponentName("com.hihonor.systemmanager", "com.hihonor.systemmanager.startupmgr.ui.StartupNormalAppListActivity")),
            // Huawei EMUI
            Intent().setComponent(ComponentName("com.huawei.systemmanager", "com.huawei.systemmanager.startupmgr.ui.StartupNormalAppListActivity")),
            Intent().setComponent(ComponentName("com.huawei.systemmanager", "com.huawei.systemmanager.optimize.process.ProtectActivity")),
            // Xiaomi / Redmi / POCO (MIUI / HyperOS)
            Intent().setComponent(ComponentName("com.miui.securitycenter", "com.miui.permcenter.autostart.AutoStartManagementActivity")),
            // OPPO / Realme (ColorOS)
            Intent().setComponent(ComponentName("com.coloros.safecenter", "com.coloros.safecenter.permission.startup.StartupAppListActivity")),
            Intent().setComponent(ComponentName("com.oppo.safe", "com.oppo.safe.permission.startup.StartupAppListActivity")),
            // Vivo
            Intent().setComponent(ComponentName("com.vivo.permissionmanager", "com.vivo.permissionmanager.activity.BgStartUpManagerActivity")),
            // Infinix / Tecno
            Intent().setComponent(ComponentName("com.transsion.phonemaster", "com.cyin.himgr.autostart.AutoStartActivity"))
        )

        for (intentMarca in intentsPosibles) {
            try {
                intentMarca.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                startActivity(intentMarca)
                return
            } catch (e: Exception) {}
        }

        // Si el fabricante bloquea el acceso directo o es Samsung/Motorola, abrimos la ficha de la app
        try {
            startActivity(Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS).apply {
                data = Uri.parse("package:$packageName")
            })
        } catch (e: Exception) {
            solicitarSinRestriccionesBateria()
        }
    }

    private fun solicitarSinRestriccionesBateria() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            val pm = getSystemService(Context.POWER_SERVICE) as PowerManager
            if (!pm.isIgnoringBatteryOptimizations(packageName)) {
                Toast.makeText(
                    this,
                    "🔋 Busca 'NotiAlDía' y selecciona 'No optimizar' o 'Sin restricciones' para funcionamiento 24/7.",
                    Toast.LENGTH_LONG
                ).show()
                try {
                    startActivity(Intent(Settings.ACTION_IGNORE_BATTERY_OPTIMIZATION_SETTINGS))
                } catch (e: Exception) {
                    try {
                        startActivity(Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS).apply {
                            data = Uri.parse("package:$packageName")
                        })
                    } catch (ex: Exception) {}
                }
            } else {
                Toast.makeText(this, "✅ Batería de Android optimizada para 24/7.", Toast.LENGTH_SHORT).show()
            }
        }
    }

    private fun reconectarComponenteLector() {
        try {
            val cn = ComponentName(this, YapeListenerService::class.java)
            packageManager.setComponentEnabledSetting(
                cn,
                PackageManager.COMPONENT_ENABLED_STATE_DISABLED,
                PackageManager.DONT_KILL_APP
            )
            packageManager.setComponentEnabledSetting(
                cn,
                PackageManager.COMPONENT_ENABLED_STATE_ENABLED,
                PackageManager.DONT_KILL_APP
            )
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N) {
                NotificationListenerService.requestRebind(cn)
            }
        } catch (e: Exception) {}
    }

    private fun verificarYMostrarOptimizaciones(alEntrar: Boolean = true) {
        try {
            val tLectorCheck = Settings.Secure.getString(contentResolver, "enabled_notification_listeners")?.contains(packageName) == true
            if (tLectorCheck) {
                reconectarComponenteLector()
            }
            val srvIntent = Intent(this, YapeListenerService::class.java)
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                startForegroundService(srvIntent)
            } else {
                startService(srvIntent)
            }
        } catch (e: Exception) {}

        val pm = getSystemService(Context.POWER_SERVICE) as PowerManager
        val tBat = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) pm.isIgnoringBatteryOptimizations(packageName) else true
        val tNot = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS) == PackageManager.PERMISSION_GRANTED else true

        if (!esSesionDueño) {
            if (tBat && tNot) return
            val layCaj = LinearLayout(this).apply {
                orientation = LinearLayout.VERTICAL
                setPadding(40, 30, 40, 20)
            }
            layCaj.addView(TextView(this).apply {
                text = "🛒 Modo Cajero Seguro (Sin leer tu Yape personal)"
                textSize = 16f
                setTypeface(null, Typeface.BOLD)
                setTextColor(Color.parseColor(COLOR_PRIMARY))
            })
            layCaj.addView(TextView(this).apply {
                text = "Tu celular NO leerá tus notificaciones personales de Yape. Solo activa estas opciones para que tu teléfono cante los cobros de la tienda:"
                textSize = 13f
                setTextColor(Color.parseColor(if (esModoOscuro) "#CBD5E1" else "#475569"))
                setPadding(0, 10, 0, 15)
            })
            layCaj.addView(crearBotonPrimario(
                this,
                if (tNot) "✅ 1. Alertas de Cobro (Permitido)" else "📢 1. Permitir Alertas de Cobro"
            ) {
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                    requestPermissions(arrayOf(Manifest.permission.POST_NOTIFICATIONS), 101)
                }
            }.apply {
                background = crearBordeRedondo(if (tNot) "#10B981" else "#0284C7", if (tNot) "#059669" else "#0284C7", 16f)
            })
            layCaj.addView(crearBotonPrimario(
                this,
                if (tBat) "✅ 2. Batería Sin Restricciones (Listo)" else "🔋 2. Mantener Activo en Segundo Plano"
            ) {
                solicitarSinRestriccionesBateria()
            }.apply {
                background = crearBordeRedondo(if (tBat) "#10B981" else "#D97706", if (tBat) "#059669" else "#D97706", 16f)
            })
            layCaj.addView(crearBotonPrimario(
                this,
                "🛡️ 3. Autorizar Segundo Plano en ${obtenerNombreMarcaDetectada()}"
            ) {
                abrirAjusteSegundoPlanoMultimarca()
            }.apply {
                background = crearBordeRedondo("#742284", "#5B146B", 16f)
            })
            AlertDialog.Builder(this)
                .setView(layCaj)
                .setPositiveButton("Entrar a Caja 🚀") { d, _ -> d.dismiss() }
                .show()
            return
        }

        val tLector = Settings.Secure.getString(contentResolver, "enabled_notification_listeners")?.contains(packageName) == true
        val completados = (if (tLector) 1 else 0) + (if (tNot) 1 else 0) + (if (tBat) 1 else 0)

        if (tLector && tBat && tNot) {
            if (!alEntrar) {
                Toast.makeText(this, "✅ Escudo 24/7 Activo (3 de 3 listos). Funciona con app cerrada o pantalla apagada.", Toast.LENGTH_LONG).show()
            }
            return
        }

        val lay = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(40, 30, 40, 20)
        }

        val txtTit = TextView(this).apply {
            text = "🛡️ Escudo 24/7 (${obtenerNombreMarcaDetectada()}) • $completados de 3 listos"
            textSize = 17f
            setTypeface(null, Typeface.BOLD)
            setTextColor(Color.parseColor(COLOR_PRIMARY))
        }
        val txtDesc = TextView(this).apply {
            text = "Activa estos permisos en el celular del Dueño para que NotiAlDía detecte y cante Yape y Plin aunque cierres la app:"
            textSize = 13f
            setTextColor(Color.parseColor(if (esModoOscuro) "#CBD5E1" else "#475569"))
            setPadding(0, 10, 0, 15)
        }
        lay.addView(txtTit)
        lay.addView(txtDesc)

        val btnLector = crearBotonPrimario(
            this,
            if (tLector) "✅ 1. Lector Yape y Plin (Activado)" else "🔔 1. Activar Lector Yape y Plin"
        ) {
            mostrarDivulgacionProminenteNotificaciones()
        }.apply {
            background = crearBordeRedondo(if (tLector) "#10B981" else "#742284", if (tLector) "#059669" else "#742284", 16f)
        }
        lay.addView(btnLector)

        val btnNotif = crearBotonPrimario(
            this,
            if (tNot) "✅ 2. Barra Guardia 24/7 y Alertas (Permitido)" else "📢 2. Permitir Notificaciones y Guardia 24/7"
        ) {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                requestPermissions(arrayOf(Manifest.permission.POST_NOTIFICATIONS), 101)
            } else {
                Toast.makeText(this@MainActivity, "✅ Permitido en esta versión de Android", Toast.LENGTH_SHORT).show()
            }
        }.apply {
            background = crearBordeRedondo(if (tNot) "#10B981" else "#0284C7", if (tNot) "#059669" else "#0284C7", 16f)
        }
        lay.addView(btnNotif)

        val btnBateria = crearBotonPrimario(
            this,
            if (tBat) "✅ 3. Batería Sin Restricciones 24/7 (Listo)" else "🔋 3. Permitir Segundo Plano con Pantalla Apagada"
        ) {
            solicitarSinRestriccionesBateria()
        }.apply {
            background = crearBordeRedondo(if (tBat) "#10B981" else "#D97706", if (tBat) "#059669" else "#D97706", 16f)
        }
        lay.addView(btnBateria)

        val btnMarcaEspecial = crearBotonPrimario(
            this,
            "🛡️ 4. Desbloquear Segundo Plano en ${obtenerNombreMarcaDetectada()}"
        ) {
            abrirAjusteSegundoPlanoMultimarca()
        }.apply {
            background = crearBordeRedondo("#4A1259", "#6B1D7B", 16f)
        }
        lay.addView(btnMarcaEspecial)

        AlertDialog.Builder(this)
            .setView(lay)
            .setPositiveButton("Continuar a mi Caja 🚀") { d, _ -> d.dismiss() }
            .show()
    }

    private fun dialogCambiarPin(prefs: android.content.SharedPreferences) {
        val lay = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL; setPadding(50, 20, 50, 10) }
        val inAct = EditText(this).apply { hint = "PIN Actual"; inputType = android.text.InputType.TYPE_CLASS_NUMBER or android.text.InputType.TYPE_NUMBER_VARIATION_PASSWORD }
        val inNue = EditText(this).apply { hint = "Nuevo PIN (4 dígitos)"; inputType = android.text.InputType.TYPE_CLASS_NUMBER or android.text.InputType.TYPE_NUMBER_VARIATION_PASSWORD }
        lay.addView(inAct); lay.addView(inNue)
        AlertDialog.Builder(this).setTitle("Cambiar PIN de Dueño").setView(lay).setPositiveButton("Actualizar") { _, _ ->
            val act = inAct.text.toString().trim()
            val nue = inNue.text.toString().trim()
            if (act == prefs.getString("pin_dueño", "1234") && nue.length >= 4) {
                prefs.edit().putString("pin_dueño", nue).apply()
                Toast.makeText(this, "✅ PIN actualizado", Toast.LENGTH_SHORT).show()
            } else {
                Toast.makeText(this, "PIN actual incorrecto o nuevo inválido", Toast.LENGTH_SHORT).show()
            }
        }.setNegativeButton("Cancelar", null).show()
    }

    private fun abrirGaleriaParaQR(requestCode: Int) {
        val intent = Intent(Intent.ACTION_GET_CONTENT).apply {
            type = "image/*"
            addCategory(Intent.CATEGORY_OPENABLE)
        }
        startActivityForResult(intent, requestCode)
    }

    private fun codificarBitmapABase64(bitmap: Bitmap): String {
        return try {
            val maxDim = 560
            val ratio = minOf(maxDim.toFloat() / bitmap.width, maxDim.toFloat() / bitmap.height, 1f)
            val w = (bitmap.width * ratio).toInt().coerceAtLeast(1)
            val h = (bitmap.height * ratio).toInt().coerceAtLeast(1)
            val escalado = Bitmap.createScaledBitmap(bitmap, w, h, true)
            val baos = ByteArrayOutputStream()
            escalado.compress(Bitmap.CompressFormat.JPEG, 82, baos)
            Base64.encodeToString(baos.toByteArray(), Base64.NO_WRAP)
        } catch (e: Exception) {
            ""
        }
    }

    private fun decodificarBase64ABitmap(base64Str: String): Bitmap? {
        return try {
            val bytes = Base64.decode(base64Str, Base64.DEFAULT)
            BitmapFactory.decodeByteArray(bytes, 0, bytes.size)
        } catch (e: Exception) {
            null
        }
    }

    private fun guardarBitmapQrInterno(bitmap: Bitmap, tipo: String): Boolean {
        return try {
            val nombreArchivo = if (tipo == "PLIN") "qr_plin_oficial.png" else "qr_yape_oficial.png"
            val maxDim = 620
            val ratio = minOf(maxDim.toFloat() / bitmap.width, maxDim.toFloat() / bitmap.height, 1f)
            val w = (bitmap.width * ratio).toInt().coerceAtLeast(1)
            val h = (bitmap.height * ratio).toInt().coerceAtLeast(1)
            val escalado = Bitmap.createScaledBitmap(bitmap, w, h, true)
            val archivo = File(filesDir, nombreArchivo)
            FileOutputStream(archivo).use { fos ->
                escalado.compress(Bitmap.CompressFormat.PNG, 100, fos)
                fos.flush()
            }
            true
        } catch (e: Exception) {
            false
        }
    }

    private fun cargarBitmapQrInterno(tipo: String): Bitmap? {
        return try {
            val nombreArchivo = if (tipo == "PLIN") "qr_plin_oficial.png" else "qr_yape_oficial.png"
            val archivo = File(filesDir, nombreArchivo)
            if (archivo.exists() && archivo.length() > 0) {
                BitmapFactory.decodeFile(archivo.absolutePath)
            } else {
                null
            }
        } catch (e: Exception) {
            null
        }
    }

    private fun tieneArchivoQrInterno(tipo: String): Boolean {
        return try {
            val nombreArchivo = if (tipo == "PLIN") "qr_plin_oficial.png" else "qr_yape_oficial.png"
            val archivo = File(filesDir, nombreArchivo)
            archivo.exists() && archivo.length() > 0
        } catch (e: Exception) {
            false
        }
    }

    private fun procesarImagenQrSeleccionada(uri: Uri, tipo: String) {
        CoroutineScope(Dispatchers.IO).launch {
            try {
                val inputStream = contentResolver.openInputStream(uri)
                val bitmap = BitmapFactory.decodeStream(inputStream)
                inputStream?.close()

                if (bitmap == null) {
                    runOnUiThread { Toast.makeText(this@MainActivity, "No se pudo cargar la imagen", Toast.LENGTH_SHORT).show() }
                    return@launch
                }

                // 1. Guardamos físicamente la imagen en disco interno (filesDir) para que NUNCA se pierda al cerrar la app
                guardarBitmapQrInterno(bitmap, tipo)

                // 2. Respaldo en Base64 ligero
                val imgBase64 = codificarBitmapABase64(bitmap)

                // 3. Intentamos extraer también la trama QR con ZXing para regenerarlo en alta nitidez
                var textoQrExtraido = ""
                try {
                    val intArray = IntArray(bitmap.width * bitmap.height)
                    bitmap.getPixels(intArray, 0, bitmap.width, 0, 0, bitmap.width, bitmap.height)
                    val source = RGBLuminanceSource(bitmap.width, bitmap.height, intArray)
                    val binaryBitmap = BinaryBitmap(HybridBinarizer(source))
                    val reader = QRCodeReader()
                    textoQrExtraido = reader.decode(binaryBitmap).text ?: ""
                } catch (e: Exception) {
                    textoQrExtraido = ""
                }

                // 4. Auto-guardado síncrono (.commit()) inmediato al seleccionar de la galería para que no se borre si cierran la app
                val prefs = getSharedPreferences("YapePrefs", Context.MODE_PRIVATE)
                if (tipo == "PLIN") {
                    qrTemporalPlinDetectado = textoQrExtraido
                    qrTemporalPlinImgBase64 = imgBase64
                    prefs.edit()
                        .putString("qr_base_plin", textoQrExtraido)
                        .putString("qr_img_base64_plin", imgBase64)
                        .commit()
                } else {
                    qrTemporalYapeDetectado = textoQrExtraido
                    qrTemporalYapeImgBase64 = imgBase64
                    prefs.edit()
                        .putString("qr_base_yape", textoQrExtraido)
                        .putString("qr_img_base64_yape", imgBase64)
                        .commit()
                }

                // 5. Sincronizar en segundo plano con la nube (empaquetando Yape + Plin)
                sincronizarQrsConServidor(prefs)

                runOnUiThread {
                    if (tipo == "PLIN") {
                        txtPreviaQrPlinDetectado.text = "✅ ¡QR de PLIN guardado permanentemente en tu negocio! 🩵"
                        txtPreviaQrPlinDetectado.setTextColor(Color.parseColor("#0284C7"))
                        btnGuardarQrDePlin.visibility = View.VISIBLE
                        Toast.makeText(this@MainActivity, "✅ ¡QR de Plin guardado permanentemente!", Toast.LENGTH_LONG).show()
                    } else {
                        txtPreviaQrDetectado.text = "✅ ¡QR de YAPE guardado permanentemente en tu negocio! 💜"
                        txtPreviaQrDetectado.setTextColor(Color.parseColor("#15803D"))
                        btnGuardarQrDeYape.visibility = View.VISIBLE
                        Toast.makeText(this@MainActivity, "✅ ¡QR de Yape guardado permanentemente!", Toast.LENGTH_LONG).show()
                    }
                    renderizarVistaQR()
                }
            } catch (e: Exception) {
                runOnUiThread {
                    Toast.makeText(this@MainActivity, "No se pudo procesar la captura seleccionada.", Toast.LENGTH_LONG).show()
                }
            }
        }
    }

    private fun sincronizarQrsConServidor(prefs: android.content.SharedPreferences) {
        val cod = prefs.getString("codigo_tienda", "") ?: ""
        if (cod.isEmpty()) return
        val qrYape = prefs.getString("qr_base_yape", "") ?: ""
        val qrPlin = prefs.getString("qr_base_plin", "") ?: ""
        if (qrYape.isEmpty() && qrPlin.isEmpty()) return
        val qrCombinado = if (qrPlin.isNotEmpty()) "$qrYape|||$qrPlin" else qrYape
        CoroutineScope(Dispatchers.IO).launch {
            try {
                val json = JSONObject().apply {
                    put("accion", "guardar_qr")
                    put("codigoTienda", cod)
                    put("qrBase", qrCombinado)
                }
                val b = json.toString().toRequestBody("application/json; charset=utf-8".toMediaType())
                client.newCall(Request.Builder().url(SERVIDOR_URL).post(b).build()).execute().close()
            } catch (e: Exception) {}
        }
    }

    private fun guardarQrSeleccionado(tipo: String) {
        val prefs = getSharedPreferences("YapePrefs", Context.MODE_PRIVATE)
        var cod = prefs.getString("codigo_tienda", "") ?: ""
        if (cod.isEmpty()) {
            cod = "TIENDA-YAPE-" + (1000..9999).random()
            prefs.edit().putString("codigo_tienda", cod).commit()
        }

        if (tipo == "PLIN") {
            if (qrTemporalPlinDetectado.isEmpty() && qrTemporalPlinImgBase64.isEmpty() && !tieneArchivoQrInterno("PLIN")) {
                Toast.makeText(this, "Primero selecciona una captura de tu QR de Plin", Toast.LENGTH_SHORT).show()
                return
            }
            val ed = prefs.edit()
            if (qrTemporalPlinDetectado.isNotEmpty()) ed.putString("qr_base_plin", qrTemporalPlinDetectado)
            if (qrTemporalPlinImgBase64.isNotEmpty()) ed.putString("qr_img_base64_plin", qrTemporalPlinImgBase64)
            ed.commit()

            sincronizarQrsConServidor(prefs)

            AlertDialog.Builder(this)
                .setTitle("¡QR de Plin Guardado Permanentemente! 🩵🎉")
                .setMessage("Tu código QR de Plin quedó grabado en la memoria permanente del teléfono y vinculado junto con Yape.\n\nAunque cierres la aplicación o reinicies el equipo, siempre estará listo en la pestaña Cobro.")
                .setPositiveButton("Listo 🛒", null)
                .show()
        } else {
            if (qrTemporalYapeDetectado.isEmpty() && qrTemporalYapeImgBase64.isEmpty() && !tieneArchivoQrInterno("YAPE")) {
                Toast.makeText(this, "Primero selecciona una captura de tu QR de Yape", Toast.LENGTH_SHORT).show()
                return
            }
            val ed = prefs.edit()
            if (qrTemporalYapeDetectado.isNotEmpty()) ed.putString("qr_base_yape", qrTemporalYapeDetectado)
            if (qrTemporalYapeImgBase64.isNotEmpty()) ed.putString("qr_img_base64_yape", qrTemporalYapeImgBase64)
            ed.commit()

            sincronizarQrsConServidor(prefs)

            AlertDialog.Builder(this)
                .setTitle("¡QR de Yape Guardado Permanentemente! 💜🎉")
                .setMessage("Tu código QR de Yape quedó grabado en la memoria permanente de tu negocio.\n\nEn la pestaña Cobro puedes mostrar tu QR de Yape y también tu QR de Plin.")
                .setPositiveButton("Listo 🛒", null)
                .show()
        }

        renderizarVistaQR()
    }

    private fun renderizarVistaQR() {
        val prefs = getSharedPreferences("YapePrefs", Context.MODE_PRIVATE)
        val tieneYape = (prefs.getString("qr_base_yape", "") ?: "").isNotEmpty() ||
            (prefs.getString("qr_img_base64_yape", "") ?: "").isNotEmpty() ||
            tieneArchivoQrInterno("YAPE")
        val tienePlin = (prefs.getString("qr_base_plin", "") ?: "").isNotEmpty() ||
            (prefs.getString("qr_img_base64_plin", "") ?: "").isNotEmpty() ||
            tieneArchivoQrInterno("PLIN")

        if (tieneYape || tienePlin) {
            layoutEstadoQrGuardado.visibility = View.VISIBLE
            val estadoYape = if (tieneYape) "✅ QR de YAPE: Guardado y Activo 💜" else "⚪ QR de YAPE: Pendiente de subir"
            val estadoPlin = if (tienePlin) "✅ QR de PLIN: Guardado y Activo 🩵" else "⚪ QR de PLIN: Pendiente de subir"
            txtEstadoQrGuardado.text = "$estadoYape\n$estadoPlin\n\nGuardados en memoria permanente. Ambos funcionan en simultáneo en la pestaña Cobro."
            if (tieneYape && tienePlin) {
                layoutAccionAdjuntarQr.visibility = View.GONE
            } else {
                layoutAccionAdjuntarQr.visibility = View.VISIBLE
            }
        } else {
            layoutAccionAdjuntarQr.visibility = View.VISIBLE
            layoutEstadoQrGuardado.visibility = View.GONE
        }
        btnGuardarQrDeYape.visibility = if (qrTemporalYapeDetectado.isNotEmpty() || qrTemporalYapeImgBase64.isNotEmpty()) View.VISIBLE else View.GONE
        btnGuardarQrDePlin.visibility = if (qrTemporalPlinDetectado.isNotEmpty() || qrTemporalPlinImgBase64.isNotEmpty()) View.VISIBLE else View.GONE
    }

    override fun onActivityResult(req: Int, res: Int, data: Intent?) {
        super.onActivityResult(req, res, data)
        if (res == RESULT_OK && data != null) {
            val acc = data.getStringExtra(AccountManager.KEY_ACCOUNT_NAME)
            if (!acc.isNullOrEmpty()) {
                if (req == REQ_GOOGLE_PICKER_REGISTRO) inCorreoRegistro.setText(acc)
                else if (req == REQ_GOOGLE_PICKER_LOGIN) inCorreoLoginDueño.setText(acc)
            }
            if (req == REQ_SELECCIONAR_IMAGEN_QR_YAPE) {
                data.data?.let { uri -> procesarImagenQrSeleccionada(uri, "YAPE") }
            } else if (req == REQ_SELECCIONAR_IMAGEN_QR_PLIN) {
                data.data?.let { uri -> procesarImagenQrSeleccionada(uri, "PLIN") }
            }
        }
    }

    private fun iniciarSincronizador() {
        jobSincronizador?.cancel()
        val prefs = getSharedPreferences("YapePrefs", Context.MODE_PRIVATE)
        val cod = prefs.getString("codigo_tienda", "") ?: ""
        val dbHelper = OfflineDatabaseHelper(this)

        jobSincronizador = CoroutineScope(Dispatchers.IO).launch {
            while (isActive) {
                val hayNet = verificarConexionInternet()
                val pendientesOffline = dbHelper.contarPendientes()

                withContext(Dispatchers.Main) {
                    if (!hayNet) {
                        bannerSinInternet.text = "📡 MODO SIN SEÑAL • Guardando cobros en SQLite local ($pendientesOffline pendientes de sincronizar)"
                        bannerSinInternet.visibility = View.VISIBLE
                    } else {
                        bannerSinInternet.visibility = View.GONE
                    }
                }

                if (hayNet) {
                    // 1. Si hay cobros almacenados en SQLite durante el corte de internet (>25 seg de antigüedad), sincronizarlos
                    val listaPendientes = dbHelper.obtenerCobrosPendientes()
                    if (listaPendientes.isNotEmpty()) {
                        var sincronizadosAhora = 0
                        for (item in listaPendientes) {
                            try {
                                // Marcar como sincronizado ANTES de enviar para evitar doble subida
                                dbHelper.marcarComoSincronizado(item.idLocal)
                                val json = JSONObject().apply {
                                    put("codigoTienda", item.codigoTienda.ifEmpty { cod })
                                    put("nombre", if (item.nombre.contains(item.metodo)) item.nombre else "${item.nombre} (${item.metodo})")
                                    put("monto", item.monto)
                                    put("cajero", item.cajero)
                                    put("fecha", item.fecha)
                                    put("hora", item.hora)
                                    put("timestamp", item.timestamp)
                                }
                                val body = json.toString().toRequestBody("application/json; charset=utf-8".toMediaType())
                                val resSync = client.newCall(Request.Builder().url(SERVIDOR_URL).post(body).build()).execute()
                                if (resSync.isSuccessful) {
                                    sincronizadosAhora++
                                } else {
                                    dbHelper.marcarComoPendiente(item.idLocal)
                                }
                                resSync.close()
                            } catch (e: Exception) {
                                dbHelper.marcarComoPendiente(item.idLocal)
                                break
                            }
                        }
                        if (sincronizadosAhora > 0) {
                            withContext(Dispatchers.Main) {
                                Toast.makeText(
                                    this@MainActivity,
                                    "☁️ $sincronizadosAhora cobro(s) guardado(s) sin señal fueron sincronizados con la nube",
                                    Toast.LENGTH_LONG
                                ).show()
                            }
                        }
                    }

                    // 2. Consultar cobros actualizados desde el servidor en la nube y verificar sesión única de cajero
                    try {
                        val cajeroAct = Uri.encode(prefs.getString("cajero_activo", "") ?: "")
                        val tokenSes = Uri.encode(prefs.getString("sesion_token_cajero", "") ?: "")
                        val url = "$SERVIDOR_URL?accion=consultar_cobros&codigoTienda=$cod&fechaFiltro=$fechaSeleccionadaFiltro&cajero=$cajeroAct&sesionToken=$tokenSes"
                        val req = Request.Builder().url(url).get().build()
                        val res = client.newCall(req).execute()
                        val jsonStr = res.body?.string() ?: "[]"
                        res.close()

                        if (jsonStr.trim().startsWith("{")) {
                            val objResp = JSONObject(jsonStr)
                            if (!esSesionDueño && objResp.optBoolean("sesion_desplazada", false)) {
                                withContext(Dispatchers.Main) {
                                    cerrarSesionCajaFinal()
                                    AlertDialog.Builder(this@MainActivity)
                                        .setTitle("🔒 Turno abierto en otro celular")
                                        .setMessage("Tu usuario de cajero se acaba de abrir en otro dispositivo. Por seguridad se cerró la sesión en este teléfono para evitar que se mezclen los turnos.")
                                        .setPositiveButton("Entendido", null)
                                        .show()
                                }
                                break
                            }
                        }

                        val array = if (jsonStr.trim().startsWith("[")) JSONArray(jsonStr) else JSONArray()
                        val horaLatido = SimpleDateFormat("HH:mm:ss", Locale.getDefault()).format(Date())

                        withContext(Dispatchers.Main) {
                            txtEstadoReceptorDueno.text = if (esSesionDueño) {
                                "🟢 Receptor Principal Activo ($horaLatido) • Anti-Yape Falso Protegido"
                            } else {
                                "🟢 Celular del Dueño en Línea ($horaLatido) • Si no suena aquí, el Yape NO entró"
                            }
                            txtEstadoReceptorDueno.setTextColor(Color.parseColor(if (esModoOscuro) "#6EE7B7" else "#065F46"))
                            txtEstadoReceptorDueno.background = crearBordeRedondo(if (esModoOscuro) "#064E3B" else "#ECFDF5", if (esModoOscuro) "#059669" else "#A7F3D0", 14f)
                        }

                        if (array.length() > 0) {
                            val ultimoCobro = array.getJSONObject(0)
                            val idCobro = ultimoCobro.optInt("id", -1)
                            val monto = ultimoCobro.optString("monto", "0.00")
                            val nombre = ultimoCobro.optString("nombre", "Cliente")
                            val horaCobro = ultimoCobro.optString("hora", "")

                            // Si el registro indica cambio de token de sesión para este cajero, expulsar sesión duplicada
                            val tokenServidorCajero = ultimoCobro.optString("sesionTokenCajero", "")
                            val miTokenActual = prefs.getString("sesion_token_cajero", "") ?: ""
                            if (!esSesionDueño && tokenServidorCajero.isNotEmpty() && miTokenActual.isNotEmpty() && tokenServidorCajero != miTokenActual) {
                                withContext(Dispatchers.Main) {
                                    cerrarSesionCajaFinal()
                                    AlertDialog.Builder(this@MainActivity)
                                        .setTitle("🔒 Turno abierto en otro celular")
                                        .setMessage("Este cajero inició sesión en otro celular. Se cerró este equipo automáticamente.")
                                        .setPositiveButton("Entendido", null)
                                        .show()
                                }
                                break
                            }

                            if (ultimoIdCobroConocido == -1) {
                                ultimoIdCobroConocido = idCobro
                            } else if (idCobro > ultimoIdCobroConocido) {
                                ultimoIdCobroConocido = idCobro
                                val nowSincMs = System.currentTimeMillis()
                                val ultimoCobroLocalMs = prefs.getLong("ultimo_cobro_local_ms", 0L)
                                val montoRecibidoDouble = monto.replace(",", ".").toDoubleOrNull() ?: 0.0
                                val huellaSincActual = "${nombre.lowercase(Locale.ROOT).trim()}|${String.format(Locale.US, "%.2f", montoRecibidoDouble)}|$horaCobro"
                                val ultimaHuellaSinc = prefs.getString("ultima_huella_sinc_vista", "") ?: ""
                                val ultimoTsSinc = prefs.getLong("ultimo_ts_sinc_visto", 0L)

                                // En el celular del Dueño (esSesionDueño == true) NUNCA canta el sincronizador porque YapeListenerService ya lo cantó.
                                // En el celular del Cajero, si ya lo cantó por Push o si es la misma huella en los últimos 90 seg, tampoco se repite.
                                val yaFueCantado = esSesionDueño ||
                                    ((nowSincMs - ultimoCobroLocalMs) < 55_000L) ||
                                    (huellaSincActual == ultimaHuellaSinc && (nowSincMs - ultimoTsSinc) < 90_000L)

                                val decirNombre = prefs.getBoolean("decir_nombre_voz", true)

                                prefs.edit()
                                    .putString("ultima_huella_sinc_vista", huellaSincActual)
                                    .putLong("ultimo_ts_sinc_visto", nowSincMs)
                                    .putString("ultimo_cobro_resumen", "$nombre|$monto|Cobro|$horaCobro")
                                    .apply()

                                withContext(Dispatchers.Main) {
                                    if (!yaFueCantado && prefs.getBoolean("voz_activa", true) && vozLista) {
                                        reproducirTimbreYVozLocal(
                                            monto = monto,
                                            nombreCliente = nombre,
                                            decirNombre = decirNombre,
                                            montoRecibido = montoRecibidoDouble
                                        )
                                        Toast.makeText(this@MainActivity, "✅ ¡Cobro confirmado! S/ $monto de $nombre", Toast.LENGTH_LONG).show()
                                    }
                                    imgQrPOS.visibility = View.GONE
                                    txtMontoQrPOS.visibility = View.GONE
                                }
                            }
                            withContext(Dispatchers.Main) { actualizarListaCaja(array) }
                        }
                    } catch (e: Exception) {}
                } else {
                    // 3. MODO SIN SEÑAL (OFFLINE): Mostrar en pantalla los cobros almacenados en SQLite local
                    val localArray = dbHelper.obtenerHistorialComoJsonArray(50)
                    withContext(Dispatchers.Main) {
                        txtEstadoReceptorDueno.text = "📡 Modo Offline SQLite • Guardando y mostrando cobros locales"
                        txtEstadoReceptorDueno.setTextColor(Color.parseColor(if (esModoOscuro) "#FDE68A" else "#92400E"))
                        txtEstadoReceptorDueno.background = crearBordeRedondo(if (esModoOscuro) "#451A03" else "#FEF3C7", if (esModoOscuro) "#D97706" else "#FDE68A", 14f)
                        actualizarListaCaja(localArray)
                    }
                }
                delay(4000L)
            }
        }
    }

    private fun obtenerFraseSegunModoYMontoCaja(montoDouble: Double): String {
        val prefs = getSharedPreferences("YapePrefs", Context.MODE_PRIVATE)
        val modo = prefs.getString("modo_frases_voz", "MOTIVADOR") ?: "MOTIVADOR"
        if (modo.equals("DIRECTO", ignoreCase = true)) {
            return ""
        }
        if (!modo.equals("BARRIO", ignoreCase = true)) {
            val motivadoras = listOf(
                "¡A seguir sumando!", "¡Excelente venta!", "¡Negocio en marcha!",
                "¡Sumando ganancias!", "¡Cliente satisfecho!", "¡El negocio crece!",
                "¡Buena racha!", "¡Caja llena!", "¡Seguimos facturando!", "¡Venta confirmada!"
            )
            return motivadoras.random()
        }
        return when {
            montoDouble <= 5.00 -> listOf(
                "¡Todo suma, caserito, para el pan!", "¡Sol a sol se llena el chanchito!",
                "¡Ya salió para el pasaje!", "¡Sencillito pero seguro, causa!",
                "¡Gota a gota se llena la caja!", "¡Para el marciano de fruta!",
                "¡Ni el banco da tanto interés!", "¡Chiquito pero cumplidor!",
                "¡Adiós fiado, hola efectivo!", "¡Para la gaseosita helada!"
            ).random()
            montoDouble <= 30.00 -> listOf(
                "¡Habla bien, ya salió para el menú ejecutivo!", "¡Caserito fino, regresa pronto!",
                "¡Con su yapecito da gusto atender!", "¡Ya salió para el chaufa con wantán!",
                "¡Esa gente cumplidora vale oro!", "¡Suave con el billete que quema!",
                "¡Así da gusto abrir temprano!", "¡Para el lomo saltado bien jugoso!",
                "¡Buena voz, cliente estrella!", "¡Sin regatear, como buen casero!"
            ).random()
            montoDouble < 100.00 -> listOf(
                "¡Uy curuju, hoy comemos pollito a la brasa con papas!", "¡Ese casero sí sabe comprar, caramba!",
                "¡Cierra la calle que llegó el patrón!", "¡Saca la vuelta a la crisis, estamos facturando!",
                "¡Hoy sale su ceviche mixto con chicharrón!", "¡Qué elegancia la de Francia!",
                "¡Asu mare, se lució el casero!", "¡Pásame la crema huancaína que hoy se festeja!",
                "¡Con este cobro nos vamos para arriba!", "¡Billetón al bolsillo, negocio bendecido!"
            ).random()
            else -> listOf(
                "¡Asu mare, llegó el tío rico del barrio!", "¡Alerta de tiburón, cierra la puerta con candado!",
                "¡Tráiganle una silla VIP y su gaseosa helada a este casero!", "¡Hoy se arma la jarana, tremendo billetón!",
                "¡Con razón tembló el celular, qué tal cobro!", "¡Nivel Dios desbloqueado en la caja!",
                "¡Guarda ese billete bajo siete llaves!", "¡Ese cliente merece estatua en la entrada!",
                "¡Qué tal golazo de media cancha!", "¡Llegó el verdadero patrón del maletín!"
            ).random()
        }
    }

    private fun reproducirTimbreYVozLocal(
        monto: String,
        nombreCliente: String = "Cliente",
        decirNombre: Boolean = true,
        montoRecibido: Double = 0.0,
        montoEsperado: Double = 0.0
    ) {
        val montoCalculado = if (montoRecibido > 0.0) montoRecibido else (monto.replace(",", ".").toDoubleOrNull() ?: 0.0)
        val esPagoIncompleto = montoEsperado > 0.0 && montoCalculado > 0.0 && montoCalculado < (montoEsperado - 0.01)
        CoroutineScope(Dispatchers.Default).launch {
            try {
                val am = getSystemService(Context.AUDIO_SERVICE) as AudioManager
                am.setStreamVolume(AudioManager.STREAM_MUSIC, am.getStreamMaxVolume(AudioManager.STREAM_MUSIC), 0)
                val tg = ToneGenerator(AudioManager.STREAM_MUSIC, 100)
                if (esPagoIncompleto) {
                    repeat(3) {
                        tg.startTone(ToneGenerator.TONE_SUP_ERROR, 190)
                        delay(240)
                    }
                } else {
                    tg.startTone(ToneGenerator.TONE_PROP_BEEP2, 180)
                    delay(220)
                }
                tg.release()
            } catch (e: Exception) {}
            val frase = if (monto == "1" || monto == "1.00") "un sol" else "$monto soles"
            val nombreLimpio = nombreCliente.replace(Regex("""\s*\(.*?\)\s*"""), "").trim()
            val fraseCliente = if (decirNombre && nombreLimpio.isNotEmpty() && !nombreLimpio.equals("Cliente", ignoreCase = true)) {
                " de $nombreLimpio"
            } else {
                ""
            }
            val modoActual = getSharedPreferences("YapePrefs", Context.MODE_PRIVATE).getString("modo_frases_voz", "MOTIVADOR") ?: "MOTIVADOR"
            val remateModo = obtenerFraseSegunModoYMontoCaja(montoCalculado)
            val mensajeVoz = if (esPagoIncompleto) {
                val faltante = String.format(Locale.US, "%.2f", montoEsperado - montoCalculado).removeSuffix(".00")
                val esperadoTxt = String.format(Locale.US, "%.2f", montoEsperado).removeSuffix(".00")
                "¡Atención caja! Se recibió $frase$fraseCliente, pero el cobro era de $esperadoTxt soles. ¡Faltan $faltante soles!"
            } else if (modoActual.equals("DIRECTO", ignoreCase = true)) {
                val metodoCaja = when {
                    nombreCliente.contains("plin", ignoreCase = true) -> "Plin"
                    nombreCliente.contains("yape", ignoreCase = true) -> "Yape"
                    else -> "Cobro"
                }
                "$metodoCaja de $frase$fraseCliente"
            } else {
                "¡Te llegó un cobro de $frase$fraseCliente! $remateModo"
            }
            motorVozCajero?.speak(mensajeVoz, TextToSpeech.QUEUE_FLUSH, null, "TTS_CAJA")
        }
    }

    private fun repetirUltimoCobroPorVoz() {
        val prefs = getSharedPreferences("YapePrefs", Context.MODE_PRIVATE)
        val resumen = prefs.getString("ultimo_cobro_resumen", "") ?: ""
        var nombre = ""
        var monto = ""
        var hora = ""

        if (resumen.isNotEmpty() && resumen.contains("|")) {
            val partes = resumen.split("|")
            nombre = partes.getOrNull(0) ?: "Cliente"
            monto = partes.getOrNull(1) ?: "0.00"
            hora = partes.getOrNull(3) ?: ""
        } else if (ultimoArrayCobrosCache.length() > 0) {
            val ult = ultimoArrayCobrosCache.getJSONObject(0)
            nombre = ult.optString("nombre", "Cliente")
            monto = ult.optString("monto", "0.00")
            hora = ult.optString("hora", "")
        }

        if (monto.isEmpty()) {
            Toast.makeText(this, "Aún no hay cobros registrados para repetir", Toast.LENGTH_SHORT).show()
            return
        }

        val nombreLimpio = nombre.replace(Regex("""\s*\(.*?\)\s*"""), "").trim()
        val textoRepetir = "Último cobro registrado: $monto soles de $nombreLimpio" +
            if (hora.isNotEmpty()) " a las $hora." else "."

        Toast.makeText(this, "🔊 $textoRepetir", Toast.LENGTH_LONG).show()
        CoroutineScope(Dispatchers.Default).launch {
            try {
                val am = getSystemService(Context.AUDIO_SERVICE) as AudioManager
                am.setStreamVolume(AudioManager.STREAM_MUSIC, am.getStreamMaxVolume(AudioManager.STREAM_MUSIC), 0)
                val tg = ToneGenerator(AudioManager.STREAM_MUSIC, 100)
                tg.startTone(ToneGenerator.TONE_PROP_BEEP2, 160)
                delay(200)
                tg.release()
            } catch (e: Exception) {}
            if (vozLista && motorVozCajero != null) {
                motorVozCajero?.speak(textoRepetir, TextToSpeech.QUEUE_FLUSH, null, "TTS_REPETIR_ULTIMO")
            }
        }
    }

    private fun consultarCobrosServidorUnaVez() {
        val prefs = getSharedPreferences("YapePrefs", Context.MODE_PRIVATE)
        val cod = prefs.getString("codigo_tienda", "") ?: ""
        CoroutineScope(Dispatchers.IO).launch {
            try {
                val url = "$SERVIDOR_URL?accion=consultar_cobros&codigoTienda=$cod&fechaFiltro=$fechaSeleccionadaFiltro"
                val res = client.newCall(Request.Builder().url(url).get().build()).execute()
                val array = JSONArray(res.body?.string() ?: "[]")
                res.close()
                withContext(Dispatchers.Main) { actualizarListaCaja(array) }
            } catch (e: Exception) {}
        }
    }

    private fun actualizarListaCaja(array: JSONArray) {
        ultimoArrayCobrosCache = array
        layoutListaCobrosCaja.removeAllViews()
        var suma = 0.0
        var sumaYape = 0.0
        var sumaPlin = 0.0
        var conteo = 0
        val fechaHoy = SimpleDateFormat("dd/MM/yyyy", Locale.getDefault()).format(Date())

        val prefs = getSharedPreferences("YapePrefs", Context.MODE_PRIVATE)
        val miCajeroActivo = (prefs.getString("cajero_activo", "") ?: "").trim()
        val textoBusqueda = if (::inBuscarCobroCaja.isInitialized) {
            inBuscarCobroCaja.text.toString().trim().lowercase(Locale.ROOT)
        } else {
            ""
        }

        val huellasVistas = HashSet<String>()

        val limiteIteracion = if (textoBusqueda.isNotEmpty()) array.length() else minOf(array.length(), 40)
        for (i in 0 until limiteIteracion) {
            val item = array.getJSONObject(i)
            val mStr = item.optString("monto", "0.00")
            val fStr = item.optString("fecha", "")
            val hStr = item.optString("hora", "")
            val nomStr = item.optString("nombre", "Cliente")
            val metStr = item.optString("metodo", "")
            val tsItem = item.optLong("timestamp", 0L)
            val cajeroItem = item.optString("cajero", "").trim()

            if (!esSesionDueño) {
                if (timestampInicioTurnoCajero > 0L && tsItem < timestampInicioTurnoCajero) continue
                // Separación multi-cajero: si el cobro fue asignado específicamente a otro cajero, no mezclarlo en esta caja
                if (cajeroItem.isNotEmpty() &&
                    !cajeroItem.equals(miCajeroActivo, ignoreCase = true) &&
                    !cajeroItem.equals("Caja", ignoreCase = true) &&
                    !cajeroItem.equals("Caja Principal", ignoreCase = true) &&
                    !cajeroItem.equals("Dueño", ignoreCase = true)
                ) {
                    continue
                }
            } else {
                if (fechaSeleccionadaFiltro.isNotEmpty() && fStr != fechaSeleccionadaFiltro) continue
                else if (fechaSeleccionadaFiltro.isEmpty() && fStr != fechaHoy) continue
            }

            if (textoBusqueda.isNotEmpty()) {
                val coincide = nomStr.lowercase(Locale.ROOT).contains(textoBusqueda) ||
                    mStr.lowercase(Locale.ROOT).contains(textoBusqueda) ||
                    hStr.lowercase(Locale.ROOT).contains(textoBusqueda) ||
                    fStr.lowercase(Locale.ROOT).contains(textoBusqueda) ||
                    metStr.lowercase(Locale.ROOT).contains(textoBusqueda) ||
                    cajeroItem.lowercase(Locale.ROOT).contains(textoBusqueda)
                if (!coincide) continue
            }

            val montoLimpio = mStr.replace(",", ".").toDoubleOrNull() ?: 0.0
            // Filtro visual anti-duplicados: si en la hoja se grabó 2 veces el mismo cliente, monto y minuto, solo mostrar y sumar 1 vez
            val claveDedupVisual = "${nomStr.lowercase(Locale.ROOT).trim()}|${String.format(Locale.US, "%.2f", montoLimpio)}|$hStr"
            if (!huellasVistas.add(claveDedupVisual)) {
                continue
            }
            suma += montoLimpio
            if (nomStr.contains("Plin", ignoreCase = true) || metStr.contains("Plin", ignoreCase = true)) {
                sumaPlin += montoLimpio
            } else {
                sumaYape += montoLimpio
            }
            conteo++

            val esPlinFila = nomStr.contains("Plin", ignoreCase = true) || metStr.contains("Plin", ignoreCase = true)
            val row = LinearLayout(this).apply {
                orientation = LinearLayout.HORIZONTAL
                gravity = Gravity.CENTER_VERTICAL
                setPadding(dp(if (esLetraGrande) 16 else 12), dp(if (esLetraGrande) 14 else 11), dp(if (esLetraGrande) 16 else 12), dp(if (esLetraGrande) 14 else 11))
                background = crearBordeRedondo(
                    if (esModoOscuro) "#1E293B" else "#FFFFFF",
                    if (esLetraGrande) "#A855F7" else (if (esModoOscuro) "#334155" else "#E8EEF5"),
                    16f
                )
                elevation = dpF(if (esLetraGrande) 3f else 1.5f)
                layoutParams = LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT).apply { setMargins(0, 0, 0, dp(if (esLetraGrande) 10 else 8)) }
            }
            val indicadorMetodo = View(this).apply {
                background = crearBordeRedondo(if (esPlinFila) "#0284C7" else "#7C268E", if (esPlinFila) "#0284C7" else "#7C268E", 99f)
                layoutParams = LinearLayout.LayoutParams(dp(4), dp(if (esLetraGrande) 30 else 24)).apply { setMargins(0, 0, dp(10), 0) }
            }
            row.addView(indicadorMetodo)
            val etiqCajero = if (cajeroItem.isNotEmpty()) " • 👤 $cajeroItem" else ""
            row.addView(TextView(this).apply {
                text = "$nomStr ($hStr$etiqCajero)"
                textSize = if (esLetraGrande) 16.5f else 13.5f
                setTypeface(Typeface.create("sans-serif-medium", Typeface.BOLD))
                setTextColor(Color.parseColor(if (esModoOscuro) "#F8FAFC" else "#0F172A"))
                layoutParams = LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f).apply { setMargins(0, 0, dp(8), 0) }
            })
            row.addView(TextView(this).apply {
                text = String.format(Locale.US, "+ S/ %.2f", montoLimpio)
                textSize = if (esLetraGrande) 17.5f else 14f
                fontFeatureSettings = "tnum"
                setTypeface(Typeface.create("sans-serif-medium", Typeface.BOLD))
                setTextColor(Color.parseColor(if (esModoOscuro) "#6EE7B7" else "#047857"))
                background = crearBordeRedondo(if (esModoOscuro) "#064E3B" else "#ECFDF5", if (esModoOscuro) "#059669" else "#A7F3D0", 12f)
                setPadding(dp(10), dp(5), dp(10), dp(5))
            })
            layoutListaCobrosCaja.addView(row)
        }
        totalVentasFiltradas = suma
        totalYapeFiltrado = sumaYape
        totalPlinFiltrado = sumaPlin
        if (conteo == 0 && textoBusqueda.isNotEmpty()) {
            layoutListaCobrosCaja.addView(TextView(this).apply {
                text = "No se encontraron cobros para \"$textoBusqueda\""
                textSize = 13f
                gravity = Gravity.CENTER
                setTextColor(Color.parseColor(if (esModoOscuro) "#94A3B8" else "#64748B"))
                setPadding(dp(12), dp(14), dp(12), dp(14))
            })
        }
        cantidadVentasFiltradas = conteo
        actualizarVistaSaldo()
    }

    private fun pedirPinDueño(prefs: android.content.SharedPreferences, onOk: () -> Unit) {
        val lay = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL; setPadding(50, 20, 50, 10) }
        val inP = EditText(this).apply { hint = "PIN (4 dígitos)"; textSize = 18f; inputType = android.text.InputType.TYPE_CLASS_NUMBER or android.text.InputType.TYPE_NUMBER_VARIATION_PASSWORD; gravity = Gravity.CENTER }
        val btnOlv = Button(this).apply {
            text = "¿Olvidaste tu PIN? Recupéralo por correo"
            textSize = 13f; setTextColor(Color.parseColor("#2563EB")); setBackgroundColor(Color.TRANSPARENT)
            setOnClickListener { solicitarRecuperacionPinPorCorreo(prefs.getString("correo_tienda", "") ?: "") }
        }
        lay.addView(inP); lay.addView(btnOlv)
        val d = AlertDialog.Builder(this).setTitle("Acceso Administrador 👑").setView(lay)
            .setPositiveButton("Ingresar", null).setNegativeButton("Cancelar", null).create()
        d.setOnShowListener {
            d.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener {
                if (inP.text.toString().trim() == prefs.getString("pin_dueño", "1234")) { d.dismiss(); onOk() }
                else Toast.makeText(this, "PIN incorrecto", Toast.LENGTH_SHORT).show()
            }
        }
        d.show()
    }

    private fun solicitarRecuperacionPinPorCorreo(correo: String) {
        AlertDialog.Builder(this).setTitle("Recuperar PIN").setMessage("¿Enviar PIN a $correo?")
            .setPositiveButton("Enviar") { _, _ ->
                CoroutineScope(Dispatchers.IO).launch {
                    try {
                        val json = JSONObject().apply { put("accion", "recuperar_pin"); put("correo", correo) }
                        val b = json.toString().toRequestBody("application/json; charset=utf-8".toMediaType())
                        val res = client.newCall(Request.Builder().url(SERVIDOR_URL).post(b).build()).execute()
                        val rJ = JSONObject(res.body?.string() ?: "")
                        res.close()
                        runOnUiThread {
                            Toast.makeText(this@MainActivity, if (rJ.optString("status") == "exito") "✅ PIN enviado a tu correo" else rJ.optString("mensaje"), Toast.LENGTH_LONG).show()
                        }
                    } catch (e: Exception) {}
                }
            }.setNegativeButton("Cancelar", null).show()
    }

    private fun agregarCajeroLocal(prefs: android.content.SharedPreferences, n: String, p: String) {
        val arr = JSONArray(prefs.getString("lista_cajeros", "[]") ?: "[]")
        arr.put(JSONObject().apply { put("nombre", n); put("pin", p) })
        prefs.edit().putString("lista_cajeros", arr.toString()).apply()
    }

    private fun recargarListaCajeros(prefs: android.content.SharedPreferences) {
        layoutListaCajerosAdmin.removeAllViews()
        val arr = JSONArray(prefs.getString("lista_cajeros", "[]") ?: "[]")
        if (arr.length() == 0) {
            layoutListaCajerosAdmin.addView(TextView(this).apply {
                text = "Aún no has creado cajeros autorizados."
                textSize = 13f
                setTextColor(Color.parseColor("#64748B"))
                setPadding(0, 8, 0, 8)
            })
            return
        }
        for (i in 0 until arr.length()) {
            val c = arr.getJSONObject(i)
            val nombreCaj = c.optString("nombre", "Cajero")
            val pinCaj = c.optString("pin", "0000")

            val filaCajero = LinearLayout(this).apply {
                orientation = LinearLayout.HORIZONTAL
                gravity = Gravity.CENTER_VERTICAL
                setPadding(dp(14), dp(11), dp(10), dp(11))
                background = crearBordeRedondo(if (esModoOscuro) "#0F172A" else "#F8FAFC", if (esModoOscuro) "#334155" else "#E2E8F0", 14f)
                layoutParams = LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT).apply {
                    setMargins(0, dp(5), 0, dp(5))
                }
            }

            var pinMostradoEnFila = false
            val txtInfo = TextView(this).apply {
                text = "👤 $nombreCaj  •  🔑 PIN: ••••"
                textSize = 13.5f
                setTypeface(Typeface.create("sans-serif-medium", Typeface.BOLD))
                setTextColor(Color.parseColor(if (esModoOscuro) "#F8FAFC" else "#1E293B"))
                layoutParams = LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f)
            }

            val btnVerPinFila = Button(this).apply {
                text = "👁️"
                textSize = 13f
                minWidth = dp(38); minimumWidth = dp(38); minHeight = dp(38); minimumHeight = dp(38)
                background = crearBordeRedondo(if (esModoOscuro) "#1E293B" else "#FFFFFF", if (esModoOscuro) "#475569" else "#CBD5E1", 10f)
                setPadding(dp(8), dp(6), dp(8), dp(6))
                layoutParams = LinearLayout.LayoutParams(LinearLayout.LayoutParams.WRAP_CONTENT, LinearLayout.LayoutParams.WRAP_CONTENT).apply {
                    setMargins(dp(4), 0, dp(4), 0)
                }
                aplicarEfectoPresion(this)
                setOnClickListener {
                    pinMostradoEnFila = !pinMostradoEnFila
                    txtInfo.text = if (pinMostradoEnFila) {
                        "👤 $nombreCaj  •  🔑 PIN: $pinCaj"
                    } else {
                        "👤 $nombreCaj  •  🔑 PIN: ••••"
                    }
                    text = if (pinMostradoEnFila) "🙈" else "👁️"
                }
            }

            val btnEditar = Button(this).apply {
                text = "✏️"
                textSize = 13f
                minWidth = dp(38); minimumWidth = dp(38); minHeight = dp(38); minimumHeight = dp(38)
                background = crearBordeRedondo(if (esModoOscuro) "#172554" else "#EFF6FF", if (esModoOscuro) "#1D4ED8" else "#BFDBFE", 10f)
                setPadding(dp(8), dp(6), dp(8), dp(6))
                layoutParams = LinearLayout.LayoutParams(LinearLayout.LayoutParams.WRAP_CONTENT, LinearLayout.LayoutParams.WRAP_CONTENT).apply {
                    setMargins(dp(4), 0, dp(4), 0)
                }
                aplicarEfectoPresion(this)
                setOnClickListener {
                    mostrarDialogoEditarCajero(prefs, i, nombreCaj, pinCaj)
                }
            }

            val btnEliminar = Button(this).apply {
                text = "🗑️"
                textSize = 13f
                minWidth = dp(38); minimumWidth = dp(38); minHeight = dp(38); minimumHeight = dp(38)
                background = crearBordeRedondo(if (esModoOscuro) "#450A0A" else "#FEF2F2", if (esModoOscuro) "#B91C1C" else "#FECACA", 10f)
                setPadding(dp(8), dp(6), dp(8), dp(6))
                layoutParams = LinearLayout.LayoutParams(LinearLayout.LayoutParams.WRAP_CONTENT, LinearLayout.LayoutParams.WRAP_CONTENT)
                aplicarEfectoPresion(this)
                setOnClickListener {
                    confirmarEliminarCajero(prefs, i, nombreCaj)
                }
            }

            filaCajero.addView(txtInfo)
            filaCajero.addView(btnVerPinFila)
            filaCajero.addView(btnEditar)
            filaCajero.addView(btnEliminar)
            layoutListaCajerosAdmin.addView(filaCajero)
        }
    }

    private fun mostrarDialogoEditarCajero(
        prefs: android.content.SharedPreferences,
        index: Int,
        nombreActual: String,
        pinActual: String
    ) {
        val lay = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(50, 24, 50, 12)
        }
        val inNuevoNombre = crearInputFintech(this, "Nombre del Cajero").apply { setText(nombreActual) }
        val filaPinEdit = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
        }
        var verPinEdit = false
        val inNuevoPin = crearInputFintech(this, "PIN secreto (4 dígitos)").apply {
            inputType = android.text.InputType.TYPE_CLASS_NUMBER or android.text.InputType.TYPE_NUMBER_VARIATION_PASSWORD
            setText(pinActual)
            layoutParams = LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f).apply {
                setMargins(0, 4, 8, 10)
            }
        }
        val btnTogglePinEdit = Button(this).apply {
            text = "👁️"
            textSize = 14f
            background = crearBordeRedondo("#F1F5F9", "#CBD5E1", 12f)
            setPadding(14, 12, 14, 12)
            layoutParams = LinearLayout.LayoutParams(LinearLayout.LayoutParams.WRAP_CONTENT, LinearLayout.LayoutParams.WRAP_CONTENT)
            setOnClickListener {
                verPinEdit = !verPinEdit
                inNuevoPin.inputType = if (verPinEdit) {
                    android.text.InputType.TYPE_CLASS_NUMBER
                } else {
                    android.text.InputType.TYPE_CLASS_NUMBER or android.text.InputType.TYPE_NUMBER_VARIATION_PASSWORD
                }
                inNuevoPin.setSelection(inNuevoPin.text.length)
                text = if (verPinEdit) "🙈" else "👁️"
            }
        }
        filaPinEdit.addView(inNuevoPin)
        filaPinEdit.addView(btnTogglePinEdit)
        lay.addView(inNuevoNombre)
        lay.addView(filaPinEdit)

        AlertDialog.Builder(this)
            .setTitle("✏️ Editar Cajero Autorizado")
            .setView(lay)
            .setPositiveButton("Guardar Cambios") { _, _ ->
                val nNuevo = inNuevoNombre.text.toString().trim()
                val pNuevo = inNuevoPin.text.toString().trim()
                if (nNuevo.isEmpty() || pNuevo.length < 4) {
                    Toast.makeText(this, "Ingresa un nombre válido y un PIN de al menos 4 dígitos", Toast.LENGTH_SHORT).show()
                    return@setPositiveButton
                }
                val arr = JSONArray(prefs.getString("lista_cajeros", "[]") ?: "[]")
                if (index in 0 until arr.length()) {
                    arr.put(index, JSONObject().apply {
                        put("nombre", nNuevo)
                        put("pin", pNuevo)
                    })
                    prefs.edit().putString("lista_cajeros", arr.toString()).apply()
                    recargarListaCajeros(prefs)
                    val cod = prefs.getString("codigo_tienda", "") ?: ""
                    CoroutineScope(Dispatchers.IO).launch {
                        try {
                            val json = JSONObject().apply {
                                put("accion", "editar_cajero")
                                put("codigoTienda", cod)
                                put("nombreAnterior", nombreActual)
                                put("nombreCajero", nNuevo)
                                put("pinCajero", pNuevo)
                            }
                            val b = json.toString().toRequestBody("application/json; charset=utf-8".toMediaType())
                            client.newCall(Request.Builder().url(SERVIDOR_URL).post(b).build()).execute().close()
                        } catch (e: Exception) {}
                    }
                    Toast.makeText(this, "✅ Cajero actualizado con PIN oculto", Toast.LENGTH_SHORT).show()
                }
            }
            .setNegativeButton("Cancelar", null)
            .show()
    }

    private fun confirmarEliminarCajero(
        prefs: android.content.SharedPreferences,
        index: Int,
        nombreCajero: String
    ) {
        AlertDialog.Builder(this)
            .setTitle("🗑️ Eliminar Cajero")
            .setMessage("¿Estás seguro de eliminar al cajero '$nombreCajero'? Ya no podrá iniciar turno con su PIN.")
            .setPositiveButton("Sí, Eliminar") { _, _ ->
                val arr = JSONArray(prefs.getString("lista_cajeros", "[]") ?: "[]")
                val nuevoArr = JSONArray()
                for (i in 0 until arr.length()) {
                    if (i != index) nuevoArr.put(arr.getJSONObject(i))
                }
                prefs.edit().putString("lista_cajeros", nuevoArr.toString()).apply()
                recargarListaCajeros(prefs)
                val cod = prefs.getString("codigo_tienda", "") ?: ""
                CoroutineScope(Dispatchers.IO).launch {
                    try {
                        val json = JSONObject().apply {
                            put("accion", "eliminar_cajero")
                            put("codigoTienda", cod)
                            put("nombreCajero", nombreCajero)
                        }
                        val b = json.toString().toRequestBody("application/json; charset=utf-8".toMediaType())
                        client.newCall(Request.Builder().url(SERVIDOR_URL).post(b).build()).execute().close()
                    } catch (e: Exception) {}
                }
                Toast.makeText(this, "🗑️ Cajero eliminado", Toast.LENGTH_SHORT).show()
            }
            .setNegativeButton("Cancelar", null)
            .show()
    }

    private fun generarBitmapQr(contenido: String, ancho: Int, alto: Int): Bitmap? {
        return try {
            val matrix = QRCodeWriter().encode(contenido, BarcodeFormat.QR_CODE, ancho, alto)
            val bmp = Bitmap.createBitmap(ancho, alto, Bitmap.Config.RGB_565)
            for (x in 0 until ancho) {
                for (y in 0 until alto) {
                    bmp.setPixel(x, y, if (matrix.get(x, y)) Color.BLACK else Color.WHITE)
                }
            }
            bmp
        } catch (e: Exception) { null }
    }

    override fun onInit(s: Int) {
        if (s == TextToSpeech.SUCCESS) {
            val localesEspañol = listOf(
                Locale("es", "PE"),
                Locale("es", "419"),
                Locale("es", "US"),
                Locale("es", "MX"),
                Locale("es", "ES"),
                Locale("es")
            )
            for (loc in localesEspañol) {
                val res = motorVozCajero?.setLanguage(loc) ?: TextToSpeech.LANG_NOT_SUPPORTED
                if (res != TextToSpeech.LANG_MISSING_DATA && res != TextToSpeech.LANG_NOT_SUPPORTED) {
                    break
                }
            }
            motorVozCajero?.setPitch(1.04f); motorVozCajero?.setSpeechRate(1.02f)
            vozLista = true
        }
    }

    override fun onDestroy() {
        jobSincronizador?.cancel(); motorVozCajero?.stop(); motorVozCajero?.shutdown()
        super.onDestroy()
    }

    // FACTORÍA VISUAL FINTECH 2026 (SOLO CAPA ESTÉTICA - DENSIDAD DP REAL)
    private fun dp(valor: Int): Int = (valor * resources.displayMetrics.density).toInt()
    private fun dpF(valor: Float): Float = valor * resources.displayMetrics.density

    private fun aplicarEfectoPresion(view: View) {
        view.setOnTouchListener { v, event ->
            when (event.actionMasked) {
                MotionEvent.ACTION_DOWN -> v.animate().scaleX(0.97f).scaleY(0.97f).setDuration(80).start()
                MotionEvent.ACTION_UP, MotionEvent.ACTION_CANCEL -> v.animate().scaleX(1f).scaleY(1f).setDuration(120).start()
            }
            false // Siempre devuelve false para respetar al 100% los onClick existentes
        }
    }

    private fun aplicarIconoVectorialIzquierda(view: TextView, resId: Int, colorHex: String, sizeDp: Int = 18) {
        try {
            val d = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.LOLLIPOP) {
                resources.getDrawable(resId, theme)?.mutate()
            } else {
                @Suppress("DEPRECATION")
                resources.getDrawable(resId)?.mutate()
            } ?: return
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.LOLLIPOP) {
                d.setTint(Color.parseColor(colorHex))
            }
            val sizePx = dp(sizeDp)
            d.setBounds(0, 0, sizePx, sizePx)
            view.setCompoundDrawables(d, null, null, null)
            view.compoundDrawablePadding = dp(7)
        } catch (e: Exception) {}
    }

    private fun crearDegradadoRedondo(
        cInicio: String,
        cFin: String,
        cBorde: String,
        radDp: Float,
        bordeDp: Float = 1f
    ) = GradientDrawable(
        GradientDrawable.Orientation.TL_BR,
        intArrayOf(Color.parseColor(cInicio), Color.parseColor(cFin))
    ).apply {
        cornerRadius = dpF(radDp)
        if (bordeDp > 0f) {
            setStroke(dp(bordeDp.toInt()).coerceAtLeast(1), Color.parseColor(cBorde))
        }
    }

    private fun crearTarjetaFintech(ctx: Context) = LinearLayout(ctx).apply {
        orientation = LinearLayout.VERTICAL
        setPadding(dp(18), dp(16), dp(18), dp(16))
        elevation = dpF(4f)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
            outlineSpotShadowColor = Color.parseColor("#180F172A")
            outlineAmbientShadowColor = Color.parseColor("#0D0F172A")
        }
        background = GradientDrawable().apply {
            setColor(Color.parseColor(if (esModoOscuro) "#1E293B" else "#FFFFFF"))
            cornerRadius = dpF(20f)
            setStroke(dp(1).coerceAtLeast(1), Color.parseColor(if (esModoOscuro) "#293548" else "#E8EEF5"))
        }
        layoutParams = LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT).apply {
            setMargins(0, 0, 0, dp(12))
        }
    }

    private fun crearBordeRedondo(cFondo: String, cBorde: String, rad: Float) = GradientDrawable().apply {
        setColor(Color.parseColor(cFondo))
        cornerRadius = dpF(rad)
        setStroke(dp(1).coerceAtLeast(1), Color.parseColor(cBorde))
    }

    private fun crearBotonPrimario(ctx: Context, txt: String, onClick: () -> Unit) = Button(ctx).apply {
        text = txt
        setTextColor(Color.WHITE)
        textSize = 14f
        setTypeface(Typeface.create("sans-serif-medium", Typeface.BOLD))
        isAllCaps = false
        elevation = dpF(3f)
        minHeight = dp(50)
        minimumHeight = dp(50)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
            outlineSpotShadowColor = Color.parseColor("#2E6B1D7B")
        }
        val shape = crearDegradadoRedondo("#7A2491", "#561666", "#561666", 16f, 0f)
        background = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.LOLLIPOP) {
            RippleDrawable(ColorStateList.valueOf(Color.parseColor("#33FFFFFF")), shape, null)
        } else shape
        setPadding(dp(16), dp(12), dp(16), dp(12))
        aplicarEfectoPresion(this)
        setOnClickListener { onClick() }
        layoutParams = LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT).apply {
            setMargins(0, dp(6), 0, dp(6))
        }
    }

    private fun crearBotonSecundario(ctx: Context, txt: String, onClick: () -> Unit) = Button(ctx).apply {
        text = txt
        setTextColor(Color.parseColor(if (esModoOscuro) "#F8FAFC" else "#0F172A"))
        textSize = 13.5f
        setTypeface(Typeface.create("sans-serif-medium", Typeface.BOLD))
        isAllCaps = false
        minHeight = dp(48)
        minimumHeight = dp(48)
        val shape = GradientDrawable().apply {
            setColor(Color.parseColor(if (esModoOscuro) "#243044" else "#F8FAFC"))
            cornerRadius = dpF(14f)
            setStroke(dp(1).coerceAtLeast(1), Color.parseColor(if (esModoOscuro) "#334155" else "#E2E8F0"))
        }
        background = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.LOLLIPOP) {
            RippleDrawable(ColorStateList.valueOf(Color.parseColor("#18000000")), shape, null)
        } else shape
        setPadding(dp(14), dp(11), dp(14), dp(11))
        aplicarEfectoPresion(this)
        setOnClickListener { onClick() }
        layoutParams = LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT).apply {
            setMargins(0, dp(5), 0, dp(5))
        }
    }

    private fun crearInputFintech(ctx: Context, hTxt: String) = EditText(ctx).apply {
        hint = hTxt
        setHintTextColor(Color.parseColor("#94A3B8"))
        setTextColor(Color.parseColor(if (esModoOscuro) "#F8FAFC" else "#0F172A"))
        textSize = 14.5f
        minHeight = dp(48)
        minimumHeight = dp(48)
        background = GradientDrawable().apply {
            setColor(Color.parseColor(if (esModoOscuro) "#0F172A" else "#F8FAFC"))
            cornerRadius = dpF(14f)
            setStroke(dp(1).coerceAtLeast(1), Color.parseColor(if (esModoOscuro) "#334155" else "#CBD5E1"))
        }
        setPadding(dp(14), dp(12), dp(14), dp(12))
        layoutParams = LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT).apply {
            setMargins(0, dp(4), 0, dp(8))
        }
    }
}
