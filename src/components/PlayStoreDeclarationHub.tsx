import React, { useState } from 'react';
import {
  FileText,
  Copy,
  Check,
  ShieldAlert,
  Terminal,
  Download,
  Sparkles,
  BadgePercent,
  CheckCircle2,
  FolderArchive,
  Store,
  Info,
  Image as ImageIcon,
  Smartphone,
  ShieldCheck,
  GitBranch,
} from 'lucide-react';

export const PlayStoreDeclarationHub: React.FC = () => {
  const [copiedKey, setCopiedKey] = useState<string | null>(null);

  const copyToClipboard = (text: string, id: string) => {
    navigator.clipboard.writeText(text);
    setCopiedKey(id);
    setTimeout(() => setCopiedKey(null), 2500);
  };

  // Generador de Icono 512x512 px para Google Play Console
  const descargarIcono512 = () => {
    const canvas = document.createElement('canvas');
    canvas.width = 512;
    canvas.height = 512;
    const ctx = canvas.getContext('2d');
    if (!ctx) return;

    // Fondo degradado morado institucional YapeAlDía
    const grad = ctx.createLinearGradient(0, 0, 512, 512);
    grad.addColorStop(0, '#742284');
    grad.addColorStop(0.6, '#4A1259');
    grad.addColorStop(1, '#1E1B4B');
    ctx.fillStyle = grad;
    ctx.fillRect(0, 0, 512, 512);

    // Círculo decorativo turquesa
    ctx.beginPath();
    ctx.arc(410, 100, 140, 0, Math.PI * 2);
    ctx.fillStyle = 'rgba(0, 209, 193, 0.16)';
    ctx.fill();

    // Marco interior brillante
    ctx.strokeStyle = 'rgba(0, 209, 193, 0.5)';
    ctx.lineWidth = 8;
    ctx.strokeRect(36, 36, 440, 440);

    // Símbolo de Altavoz / Soles S/
    ctx.fillStyle = '#00D1C1';
    ctx.font = '900 138px sans-serif';
    ctx.textAlign = 'center';
    ctx.fillText('S/ 🔊', 256, 235);

    // Nombre YapeAlDía
    ctx.fillStyle = '#FFFFFF';
    ctx.font = '900 68px sans-serif';
    ctx.fillText('YapeAlDía', 256, 345);

    // Subtítulo
    ctx.fillStyle = '#E9D5FF';
    ctx.font = 'bold 28px sans-serif';
    ctx.fillText('VOZ Y CAJA 24/7', 256, 405);

    const url = canvas.toDataURL('image/png');
    const a = document.createElement('a');
    a.href = url;
    a.download = 'YapeAlDia_Icono_512x512.png';
    a.click();
  };

  // Generador de Gráfico de Funciones 1024x500 px para Google Play Console
  const descargarBanner1024x500 = () => {
    const canvas = document.createElement('canvas');
    canvas.width = 1024;
    canvas.height = 500;
    const ctx = canvas.getContext('2d');
    if (!ctx) return;

    const grad = ctx.createLinearGradient(0, 0, 1024, 500);
    grad.addColorStop(0, '#3B0764');
    grad.addColorStop(0.5, '#4A1259');
    grad.addColorStop(1, '#0F172A');
    ctx.fillStyle = grad;
    ctx.fillRect(0, 0, 1024, 500);

    // Resplandor turquesa
    ctx.beginPath();
    ctx.arc(850, 250, 230, 0, Math.PI * 2);
    ctx.fillStyle = 'rgba(16, 185, 129, 0.15)';
    ctx.fill();

    // Píldora superior
    ctx.fillStyle = '#10B981';
    ctx.fillRect(70, 75, 340, 42);
    ctx.fillStyle = '#052E16';
    ctx.font = '900 20px sans-serif';
    ctx.textAlign = 'left';
    ctx.fillText('🔊 ASISTENTE DE VOZ Y CAJA POS', 88, 103);

    // Título principal
    ctx.fillStyle = '#FFFFFF';
    ctx.font = '900 76px sans-serif';
    ctx.fillText('YapeAlDía', 70, 210);

    // Subtítulo
    ctx.fillStyle = '#38BDF8';
    ctx.font = 'bold 34px sans-serif';
    ctx.fillText('Canta tus cobros de Yape y Plin al instante', 70, 270);

    // Bullets
    ctx.fillStyle = '#E2E8F0';
    ctx.font = 'bold 24px sans-serif';
    ctx.fillText('✅ Funciona 24/7 con pantalla apagada o minimizada', 70, 340);
    ctx.fillText('✅ QR Dinámico de mostrador + Respaldo Offline SQLite', 70, 385);
    ctx.fillText('✅ Sincronización en vivo para Dueño y Cajeros', 70, 430);

    // Tarjeta simulada a la derecha
    ctx.fillStyle = '#FFFFFF';
    ctx.fillRect(740, 90, 220, 320);
    ctx.fillStyle = '#742284';
    ctx.fillRect(740, 90, 220, 60);
    ctx.fillStyle = '#FFFFFF';
    ctx.font = 'bold 20px sans-serif';
    ctx.textAlign = 'center';
    ctx.fillText('COBRO VERIFICADO', 850, 127);

    ctx.fillStyle = '#059669';
    ctx.font = '900 44px sans-serif';
    ctx.fillText('+ S/ 25.00', 850, 235);

    ctx.fillStyle = '#334155';
    ctx.font = 'bold 20px sans-serif';
    ctx.fillText('Juan Pérez (Yape)', 850, 290);
    ctx.fillStyle = '#10B981';
    ctx.fillText('🔊 Anunciado por Voz', 850, 345);

    const url = canvas.toDataURL('image/png');
    const a = document.createElement('a');
    a.href = url;
    a.download = 'YapeAlDia_GraficoFunciones_1024x500.png';
    a.click();
  };

  // Generador de Capturas de Pantalla Verticales (1080x1920 px) para Play Store
  const descargarCapturaTelefono = (numero: 1 | 2) => {
    const canvas = document.createElement('canvas');
    canvas.width = 1080;
    canvas.height = 1920;
    const ctx = canvas.getContext('2d');
    if (!ctx) return;

    const grad = ctx.createLinearGradient(0, 0, 1080, 1920);
    grad.addColorStop(0, '#2B0938');
    grad.addColorStop(1, '#0B0F19');
    ctx.fillStyle = grad;
    ctx.fillRect(0, 0, 1080, 1920);

    ctx.fillStyle = '#00D1C1';
    ctx.font = '900 42px sans-serif';
    ctx.textAlign = 'center';
    ctx.fillText('YAPEALDÍA • PUNTO DE VENTA', 540, 150);

    ctx.fillStyle = '#FFFFFF';
    ctx.font = '900 68px sans-serif';
    if (numero === 1) {
      ctx.fillText('Canta tus cobros en voz alta', 540, 250);
      ctx.fillStyle = '#CBD5E1';
      ctx.font = 'bold 38px sans-serif';
      ctx.fillText('Con pantalla apagada o minimizada 24/7', 540, 320);
    } else {
      ctx.fillText('QR Dinámico y Caja Diaria', 540, 250);
      ctx.fillStyle = '#CBD5E1';
      ctx.font = 'bold 38px sans-serif';
      ctx.fillText('Respaldo SQLite Offline + Reportes CSV', 540, 320);
    }

    // Tarjeta simulada de teléfono
    ctx.fillStyle = '#1E293B';
    ctx.fillRect(90, 420, 900, 1340);
    ctx.strokeStyle = '#742284';
    ctx.lineWidth = 8;
    ctx.strokeRect(90, 420, 900, 1340);

    // Header interno
    ctx.fillStyle = '#4A1259';
    ctx.fillRect(130, 470, 820, 260);
    ctx.fillStyle = '#A7F3D0';
    ctx.font = 'bold 30px sans-serif';
    ctx.fillText('🟢 GUARDIA 24/7 ACTIVO • TIENDA-YAPE', 540, 540);
    ctx.fillStyle = '#FFFFFF';
    ctx.font = '900 86px sans-serif';
    ctx.fillText('S/ 845.50', 540, 665);

    // Vouchers simulados
    const items =
      numero === 1
        ? [
            ['YAPE • Valeria Mendoza', '+ S/ 25.00', 'Verificado por Notificación Real'],
            ['PLIN • Rodrigo Castillo', '+ S/ 48.00', 'Verificado por Notificación Real'],
            ['YAPE • Camila Paredes', '+ S/ 15.50', 'Sincronizado en Nube 24/7'],
          ]
        : [
            ['QR Dinámico de Mostrador', 'S/ 20.00', 'Escanea con Yape o Plin'],
            ['Respaldo SQLite Local', '100% Seguro', 'Funciona incluso sin señal WiFi'],
            ['Exportación Contable CSV', 'Excel Listo', 'Cierre de turno para Dueño y Cajero'],
          ];

    items.forEach((it, idx) => {
      const y = 800 + idx * 280;
      ctx.fillStyle = '#0F172A';
      ctx.fillRect(130, y, 820, 230);
      ctx.strokeStyle = '#334155';
      ctx.lineWidth = 3;
      ctx.strokeRect(130, y, 820, 230);

      ctx.textAlign = 'left';
      ctx.fillStyle = '#FFFFFF';
      ctx.font = 'bold 38px sans-serif';
      ctx.fillText(it[0], 175, y + 95);

      ctx.fillStyle = '#38BDF8';
      ctx.font = 'bold 28px sans-serif';
      ctx.fillText('✅ ' + it[2], 175, y + 165);

      ctx.textAlign = 'right';
      ctx.fillStyle = '#10B981';
      ctx.font = '900 46px sans-serif';
      ctx.fillText(it[1], 905, y + 125);
    });

    const url = canvas.toDataURL('image/png');
    const a = document.createElement('a');
    a.href = url;
    a.download = `YapeAlDia_Captura_PlayStore_${numero}.png`;
    a.click();
  };

  const nombreApp = 'YapeAlDía: Notificaciones y Cobros';
  const descripcionCorta = 'Asistente de voz y caja para cobros de Yape y Plin en tu negocio. 100% gratis.';

  const descripcionCompleta = `YapeAlDía es la herramienta gratuita de caja y asistente de voz en tiempo real para comerciantes, emprendedores y pequeños negocios en el Perú que cobran con Yape y Plin.

🔊 CANTA TUS COBROS AL INSTANTE (24/7 CON PANTALLA APAGADA O MINIMIZADA)
¡No pierdas tiempo revisando el celular del dueño a cada momento! YapeAlDía escucha las notificaciones de pagos entrantes y anuncia en voz alta por el altavoz el monto recibido y el nombre del cliente con frases de ánimo comerciales, incluso cuando el celular está bloqueado en el bolsillo o minimizado.

🛒 PUNTO DE VENTA Y QR DINÁMICO DE MOSTRADOR
- Adjunta la captura de pantalla de tu código QR de Yape una sola vez.
- Genera automáticamente tu identificador de tienda único para sincronizar con tus cajeros.
- Marca el monto de la venta en el teclado táctil de la app y muestra el QR con el monto exacto para que el cliente escanee y pague sin errores.

📊 CONTROL DE VENTAS, RESPALDO OFFLINE SQLITE Y EXPORTACIÓN CSV
- Historial detallado de cobros con fecha, hora exacta y desglose automático entre Yape y Plin.
- Respaldo Offline en SQLite Local: si tu tienda se queda momentáneamente sin internet, los cobros se guardan localmente y se sincronizan solos con la nube al volver la señal.
- Exportación de reportes en formato CSV (Excel) y envío de cierre de caja por WhatsApp.

🔒 100% SEGURO Y PRIVADO
- YapeAlDía es un asistente independiente: NO solicita contraseñas bancarias ni tiene acceso a tu dinero o cuentas de banco.
- Solo lee notificaciones emitidas por las aplicaciones de pago peruanas autorizadas (Yape, Plin de Interbank, BBVA, Scotiabank).
- NO lee mensajes privados de WhatsApp, llamadas ni SMS.
- Completamente gratuita.

Nota de descargo: YapeAlDía es una herramienta desarrollada de forma independiente para apoyar a los comerciantes peruanos. No tiene afiliación ni representa oficialmente al Banco de Crédito del Perú (BCP/Yape) ni al consorcio Plin.`;

  const declaracionGooglePlay = `DECLARACIÓN OFICIAL 1: ACCESO A NOTIFICACIONES (BIND_NOTIFICATION_LISTENER_SERVICE)
Sección en Play Console: App Content > Special App Access > Notification Listener
Pregunta de Google: "¿Por qué tu aplicación requiere acceso a las notificaciones del dispositivo?"

Respuesta oficial para aprobación (Copiar y pegar):
-------------------------------------------------------------------------------------
Nuestra aplicación 'YapeAlDía' es una utilidad de punto de venta (POS) y asistencia de cobro diseñada para pequeños comerciantes y negocios en Perú.

1. PROPÓSITO ESENCIAL:
La funcionalidad central de la aplicación consiste en escuchar en tiempo real las notificaciones de comprobantes de pago entrantes emitidas exclusivamente por las aplicaciones bancarias locales (Yape del BCP, Plin de Interbank, BBVA y Scotiabank) para anunciar en voz alta mediante síntesis de voz (Text-to-Speech) el monto cobrado al cajero y registrar la venta en la caja del negocio.

2. MINIMIZACIÓN Y FILTRADO ESTRICTO DE DATOS:
- La aplicación filtra en memoria el nombre del paquete (package name) de origen y descarta de manera instantánea cualquier notificación que no pertenezca a las aplicaciones bancarias autorizadas.
- No se accede, lee, procesa ni almacena ninguna notificación personal, mensajes de chat (como WhatsApp, Telegram o SMS) ni información sensible privada.

3. PRIVACIDAD Y DIVULGACIÓN DESTACADA:
- Antes de que el usuario habilite el permiso en los ajustes del sistema operativo, la aplicación presenta una pantalla de divulgación prominente (in-app disclosure) explicando claramente qué notificaciones se procesan, con qué fin y solicitando el consentimiento explícito del usuario.
- La aplicación es 100% gratuita y los datos de las transacciones no se comparten, transmiten ni comercializan con terceros.
-------------------------------------------------------------------------------------`;

  const declaracionForegroundService = `DECLARACIÓN OFICIAL 2: SERVICIO EN PRIMER PLANO (FOREGROUND_SERVICE_DATA_SYNC)
Sección en Play Console: App Content > Foreground service permissions (Android 14 / SDK 34)
Tipo seleccionado: DATA_SYNC (Sincronización de datos)

Respuesta oficial para aprobación (Copiar y pegar):
-------------------------------------------------------------------------------------
YapeAlDía utiliza un servicio en primer plano del tipo DATA_SYNC (con notificación visible permanente "YapeAlDía Activo 24/7") para sincronizar en tiempo real los comprobantes de cobro almacenados en la base de datos SQLite local del comerciante hacia la caja registradora en la nube del punto de venta (POS) y los dispositivos de sus cajeros autorizados.

Si esta sincronización se interrumpiera cuando el comerciante bloquea la pantalla de su teléfono o minimiza la aplicación en el mostrador, los cajeros no recibirían la confirmación de pago del cliente, deteniendo la operación comercial de la tienda. El usuario tiene control total sobre el servicio y ve en todo momento la notificación activa en la barra de estado.
-------------------------------------------------------------------------------------`;

  const workflowYamlGitHub = `name: Compilar APK y AAB Play Store

on:
  push:
    branches: [ "main" ]
  workflow_dispatch:

jobs:
  build:
    runs-on: ubuntu-latest

    steps:
      - name: Descargar codigo
        uses: actions/checkout@v4

      - name: Instalar Java 17
        uses: actions/setup-java@v4
        with:
          java-version: '17'
          distribution: 'temurin'

      - name: Generar Keystore Oficial de Firma Release (si no existe)
        run: |
          if [ ! -f app/yapealdia-release.jks ]; then
            keytool -genkeypair -v \\
              -keystore app/yapealdia-release.jks \\
              -alias yapealdia \\
              -keyalg RSA \\
              -keysize 2048 \\
              -validity 10000 \\
              -storepass YapeAlDia2026 \\
              -keypass YapeAlDia2026 \\
              -dname "CN=YapeAlDia, OU=ComercioPeru, O=YapeAlDia, L=Lima, ST=Lima, C=PE"
          fi

      - name: Configurar Gradle
        uses: gradle/actions/setup-gradle@v3
        with:
          gradle-version: '8.5'

      - name: Compilar APK de Pruebas y AAB Oficial para Google Play
        run: gradle assembleDebug bundleRelease

      - name: Subir APK generado (Para probar en celular)
        uses: actions/upload-artifact@v4
        with:
          name: App-Yape-Notifier
          path: app/build/outputs/apk/debug/app-debug.apk

      - name: Subir AAB Oficial Firmado (Para subir a Google Play Console)
        uses: actions/upload-artifact@v4
        with:
          name: PlayStore-YapeAlDia-AAB
          path: |
            app/build/outputs/bundle/release/app-release.aab
            app/yapealdia-release.jks`;

  const politicaPrivacidadNotiCobros = `# POLÍTICA DE PRIVACIDAD DE YAPEALDÍA (YAPE & PLIN)
Última actualización: Noviembre 2026

YapeAlDía ("la Aplicación", desarrollada de forma independiente para comerciantes del Perú) respeta y protege la privacidad de todos sus usuarios conforme a las directrices de Google Play Store y la Ley de Protección de Datos Personales (Ley N° 29733 del Perú).

### 1. Naturaleza Gratuita de la Aplicación
YapeAlDía se distribuye de manera 100% gratuita a través de Google Play Store. No contiene costos ocultos, no requiere suscripciones pagadas y no comercializa datos de los usuarios.

### 2. Acceso a Notificaciones (NotificationListenerService)
La Aplicación utiliza el servicio BIND_NOTIFICATION_LISTENER_SERVICE de Android exclusivamente para:
- Detectar comprobantes de pago entrantes de billeteras electrónicas peruanas (Yape y Plin).
- Extraer el monto en Soles (S/) y el nombre del cliente para anunciar el pago por el altavoz del comerciante mediante Text-to-Speech.
- Registrar el cobro en la base de datos SQLite local y sincronizarlo con el historial de caja del comerciante.

La Aplicación NO lee, almacena ni transmite mensajes de WhatsApp, redes sociales ni SMS personales.

### 3. Servicio en Primer Plano 24/7 (FOREGROUND_SERVICE_DATA_SYNC)
Se utiliza para mantener activa la sincronización entre la base de datos SQLite local y la caja del negocio cuando el dispositivo tiene la pantalla bloqueada o minimizada, mostrando en todo momento un aviso visible en la barra de estado.

### 4. Seguridad Financiera
YapeAlDía NO solicita contraseñas bancarias, tokens ni números de tarjeta, y no tiene acceso a los fondos bancarios de los usuarios.

### 5. Contacto
Para consultas sobre privacidad:
WhatsApp Oficial: +51 916 224 843`;

  return (
    <div className="space-y-8 animate-fadeIn">
      {/* 1. BANNER DE DESCARGA DEL PROYECTO LISTO PARA GITHUB Y PLAY STORE */}
      <div className="bg-gradient-to-r from-emerald-950/70 via-purple-950/40 to-slate-900 border border-emerald-500/40 rounded-3xl p-6 sm:p-8 shadow-2xl flex flex-col md:flex-row items-start md:items-center justify-between gap-5">
        <div className="space-y-1.5 max-w-2xl">
          <div className="inline-flex items-center gap-1.5 px-3 py-0.5 rounded-full bg-emerald-500/10 text-emerald-400 border border-emerald-500/30 text-xs font-bold">
            <CheckCircle2 className="w-3.5 h-3.5" />
            <span>Paquete Oficial • Incluye Generador .AAB para Google Play</span>
          </div>
          <h2 className="text-xl sm:text-2xl font-extrabold text-white tracking-tight flex items-center gap-2">
            <FolderArchive className="w-6 h-6 text-purple-400 shrink-0" />
            <span>Centro de Publicación en Google Play Store (YapeAlDía)</span>
          </h2>
          <p className="text-slate-300 text-xs sm:text-sm leading-relaxed">
            Descarga el proyecto ZIP actualizado (incluye <code className="text-emerald-300">OfflineDatabaseHelper.kt</code>,{' '}
            <code className="text-emerald-300">build.gradle.kts</code> firmado para release y el flujo{' '}
            <code className="text-emerald-300">.github/workflows/build.yml</code> que genera el archivo{' '}
            <strong>app-release.aab</strong>).
          </p>
        </div>

        <a
          href="/noticobros-playstore-ready.zip"
          download="yapealdia-playstore-ready.zip"
          className="flex items-center gap-2.5 bg-gradient-to-r from-emerald-600 to-teal-600 hover:from-emerald-500 hover:to-teal-500 text-white font-bold px-5 py-3.5 rounded-2xl text-xs sm:text-sm shadow-xl shadow-emerald-600/20 transition shrink-0"
        >
          <Download className="w-5 h-5" />
          <span>Descargar Proyecto Completo (.ZIP)</span>
        </a>
      </div>

      {/* 2. GENERADOR DE ACTIVOS GRÁFICOS OFICIALES PARA PLAY CONSOLE (1 CLIC) */}
      <div className="bg-slate-900/90 border border-purple-500/30 rounded-3xl p-6 sm:p-7 shadow-xl space-y-5">
        <div className="flex items-start gap-3.5">
          <div className="w-11 h-11 rounded-2xl bg-purple-500/20 border border-purple-500/30 flex items-center justify-center text-purple-400 shrink-0">
            <ImageIcon className="w-6 h-6" />
          </div>
          <div>
            <span className="text-[10px] uppercase font-bold tracking-wider px-2.5 py-0.5 rounded-full bg-purple-500/20 text-purple-300 border border-purple-500/30">
              Paso 1 en Play Console • Gráficos Obligatorios
            </span>
            <h3 className="text-lg font-extrabold text-white mt-1">
              Descarga las Imágenes Oficiales con las Medidas Exactas de Google Play
            </h3>
            <p className="text-xs text-slate-400 mt-0.5">
              Google Play rechaza imágenes que no tengan los píxeles exactos. Haz clic en cada botón para generar y descargar los archivos PNG listos para subir en <strong>"Ficha de Play Store principal"</strong>:
            </p>
          </div>
        </div>

        <div className="grid grid-cols-1 sm:grid-cols-2 lg:grid-cols-4 gap-3.5">
          <button
            onClick={descargarIcono512}
            className="p-4 rounded-2xl bg-slate-950 hover:bg-purple-950/40 border border-purple-500/30 text-left transition group flex flex-col justify-between gap-3"
          >
            <div>
              <span className="text-[10px] font-bold uppercase text-purple-400 block">
                Icono de la App
              </span>
              <span className="text-sm font-black text-white block mt-0.5">
                512 x 512 px (PNG)
              </span>
              <span className="text-[11px] text-slate-400 block mt-1">
                Logo oficial de YapeAlDía en alta resolución.
              </span>
            </div>
            <div className="flex items-center gap-1.5 text-xs font-bold text-emerald-400 group-hover:translate-x-1 transition">
              <Download className="w-4 h-4" />
              <span>Descargar Icono 512x512</span>
            </div>
          </button>

          <button
            onClick={descargarBanner1024x500}
            className="p-4 rounded-2xl bg-slate-950 hover:bg-cyan-950/40 border border-cyan-500/30 text-left transition group flex flex-col justify-between gap-3"
          >
            <div>
              <span className="text-[10px] font-bold uppercase text-cyan-400 block">
                Gráfico de Funciones
              </span>
              <span className="text-sm font-black text-white block mt-0.5">
                1024 x 500 px (PNG)
              </span>
              <span className="text-[11px] text-slate-400 block mt-1">
                Banner promocional de cabecera para Google Play.
              </span>
            </div>
            <div className="flex items-center gap-1.5 text-xs font-bold text-emerald-400 group-hover:translate-x-1 transition">
              <Download className="w-4 h-4" />
              <span>Descargar Banner 1024x500</span>
            </div>
          </button>

          <button
            onClick={() => descargarCapturaTelefono(1)}
            className="p-4 rounded-2xl bg-slate-950 hover:bg-slate-800 border border-slate-700 text-left transition group flex flex-col justify-between gap-3"
          >
            <div>
              <span className="text-[10px] font-bold uppercase text-emerald-400 block">
                Captura de Teléfono #1
              </span>
              <span className="text-sm font-black text-white block mt-0.5">
                1080 x 1920 px (9:16)
              </span>
              <span className="text-[11px] text-slate-400 block mt-1">
                Muestra los cobros verificados y el Guardia 24/7.
              </span>
            </div>
            <div className="flex items-center gap-1.5 text-xs font-bold text-emerald-400 group-hover:translate-x-1 transition">
              <Smartphone className="w-4 h-4" />
              <span>Descargar Captura #1</span>
            </div>
          </button>

          <button
            onClick={() => descargarCapturaTelefono(2)}
            className="p-4 rounded-2xl bg-slate-950 hover:bg-slate-800 border border-slate-700 text-left transition group flex flex-col justify-between gap-3"
          >
            <div>
              <span className="text-[10px] font-bold uppercase text-emerald-400 block">
                Captura de Teléfono #2
              </span>
              <span className="text-sm font-black text-white block mt-0.5">
                1080 x 1920 px (9:16)
              </span>
              <span className="text-[11px] text-slate-400 block mt-1">
                Muestra el QR Dinámico y el respaldo SQLite Offline.
              </span>
            </div>
            <div className="flex items-center gap-1.5 text-xs font-bold text-emerald-400 group-hover:translate-x-1 transition">
              <Smartphone className="w-4 h-4" />
              <span>Descargar Captura #2</span>
            </div>
          </button>
        </div>
      </div>

      {/* 3. WORKFLOW AUTOMÁTICO GITHUB ACTIONS PARA GENERAR EL ARCHIVO .AAB */}
      <div className="bg-slate-900/90 border border-cyan-500/30 rounded-3xl p-6 sm:p-7 shadow-xl space-y-4">
        <div className="flex flex-col sm:flex-row sm:items-center justify-between gap-3">
          <div className="flex items-center gap-3">
            <div className="w-10 h-10 rounded-2xl bg-cyan-500/20 border border-cyan-500/30 flex items-center justify-center text-cyan-400 shrink-0">
              <GitBranch className="w-5 h-5" />
            </div>
            <div>
              <span className="text-[10px] uppercase font-bold tracking-wider px-2 py-0.5 rounded-full bg-cyan-500/20 text-cyan-300">
                Paso 2 • Compilar Archivo Oficial app-release.aab en GitHub
              </span>
              <h3 className="text-base sm:text-lg font-bold text-white mt-0.5">
                Archivo <code className="text-cyan-300">.github/workflows/build.yml</code> (Genera APK + AAB Firmado)
              </h3>
            </div>
          </div>

          <button
            onClick={() => copyToClipboard(workflowYamlGitHub, 'workflow-aab')}
            className="flex items-center gap-1.5 px-4 py-2 rounded-xl bg-cyan-600 hover:bg-cyan-500 text-white text-xs font-bold transition shrink-0"
          >
            {copiedKey === 'workflow-aab' ? (
              <>
                <Check className="w-4 h-4" />
                <span>¡Copiado!</span>
              </>
            ) : (
              <>
                <Copy className="w-4 h-4" />
                <span>Copiar build.yml</span>
              </>
            )}
          </button>
        </div>

        <p className="text-xs text-slate-300 leading-relaxed">
          Reemplaza el contenido de tu archivo <code className="text-cyan-300">.github/workflows/build.yml</code> en GitHub con este código (también viene incluido dentro del ZIP). Cuando termine de compilar en <strong>GitHub Actions</strong>, verás un nuevo botón de descarga llamado <strong className="text-emerald-400">"PlayStore-YapeAlDia-AAB"</strong> que contiene el archivo **`app-release.aab`** listo para subir a Google Play Console:
        </p>

        <pre className="p-4 rounded-2xl bg-slate-950 border border-slate-800 text-cyan-200 font-mono text-xs overflow-x-auto leading-relaxed max-h-72">
          {workflowYamlGitHub}
        </pre>
      </div>

      {/* 4. DECLARACIONES DE PERMISOS ESPECIALES (LISTENER + FOREGROUND SERVICE 24/7) */}
      <div className="grid grid-cols-1 lg:grid-cols-2 gap-6">
        {/* Declaración 1: Notification Listener */}
        <div className="bg-slate-900/90 border border-amber-500/30 rounded-3xl p-6 shadow-xl flex flex-col justify-between space-y-4">
          <div className="space-y-2">
            <div className="flex items-center justify-between gap-2">
              <span className="inline-flex items-center gap-1.5 text-xs font-bold text-amber-400">
                <ShieldAlert className="w-4 h-4" />
                <span>Declaración 1: Lector de Notificaciones</span>
              </span>
              <button
                onClick={() => copyToClipboard(declaracionGooglePlay, 'decl-listener')}
                className="flex items-center gap-1.5 px-3 py-1.5 rounded-xl bg-amber-500/20 hover:bg-amber-500/30 text-amber-300 border border-amber-500/30 text-xs font-bold transition"
              >
                {copiedKey === 'decl-listener' ? <Check className="w-3.5 h-3.5" /> : <Copy className="w-3.5 h-3.5" />}
                <span>{copiedKey === 'decl-listener' ? 'Copiado' : 'Copiar Respuesta'}</span>
              </button>
            </div>
            <p className="text-[11px] text-slate-400">
              Pega este texto en <strong>Play Console &gt; Contenido de la app &gt; Acceso especial de apps &gt; Acceso a notificaciones</strong>:
            </p>
          </div>

          <pre className="p-4 rounded-2xl bg-slate-950 border border-slate-800 text-slate-300 font-mono text-[11px] whitespace-pre-wrap leading-relaxed max-h-72 overflow-y-auto">
            {declaracionGooglePlay}
          </pre>
        </div>

        {/* Declaración 2: Foreground Service 24/7 */}
        <div className="bg-slate-900/90 border border-emerald-500/30 rounded-3xl p-6 shadow-xl flex flex-col justify-between space-y-4">
          <div className="space-y-2">
            <div className="flex items-center justify-between gap-2">
              <span className="inline-flex items-center gap-1.5 text-xs font-bold text-emerald-400">
                <ShieldCheck className="w-4 h-4" />
                <span>Declaración 2: Servicio 24/7 (DATA_SYNC)</span>
              </span>
              <button
                onClick={() => copyToClipboard(declaracionForegroundService, 'decl-fg')}
                className="flex items-center gap-1.5 px-3 py-1.5 rounded-xl bg-emerald-500/20 hover:bg-emerald-500/30 text-emerald-300 border border-emerald-500/30 text-xs font-bold transition"
              >
                {copiedKey === 'decl-fg' ? <Check className="w-3.5 h-3.5" /> : <Copy className="w-3.5 h-3.5" />}
                <span>{copiedKey === 'decl-fg' ? 'Copiado' : 'Copiar Respuesta'}</span>
              </button>
            </div>
            <p className="text-[11px] text-slate-400">
              Pega este texto en <strong>Play Console &gt; Contenido de la app &gt; Permisos de servicios en primer plano &gt; DATA_SYNC</strong>:
            </p>
          </div>

          <pre className="p-4 rounded-2xl bg-slate-950 border border-slate-800 text-slate-300 font-mono text-[11px] whitespace-pre-wrap leading-relaxed max-h-72 overflow-y-auto">
            {declaracionForegroundService}
          </pre>
        </div>
      </div>

      {/* 5. FICHA DE LA TIENDA (NOMBRE, DESCRIPCIÓN CORTA Y COMPLETA) */}
      <div className="bg-slate-900/80 border border-slate-800 rounded-3xl p-6 shadow-xl space-y-5">
        <div className="flex items-center gap-2 text-purple-400 font-bold text-sm">
          <Store className="w-4 h-4" />
          <span>Textos Oficiales para "Ficha de Play Store principal" (100% Gratuita)</span>
        </div>

        <div className="grid grid-cols-1 md:grid-cols-2 gap-4">
          <div className="bg-slate-950 p-4 rounded-2xl border border-slate-800 space-y-2">
            <div className="flex items-center justify-between text-xs text-slate-400">
              <span>Nombre de la aplicación (Máx. 30 caracteres)</span>
              <button
                onClick={() => copyToClipboard(nombreApp, 'nombre')}
                className="text-purple-400 hover:text-purple-300 flex items-center gap-1 font-semibold"
              >
                {copiedKey === 'nombre' ? <Check className="w-3.5 h-3.5" /> : <Copy className="w-3.5 h-3.5" />}
                <span>{copiedKey === 'nombre' ? 'Copiado' : 'Copiar'}</span>
              </button>
            </div>
            <div className="text-sm font-bold text-white">{nombreApp}</div>
          </div>

          <div className="bg-slate-950 p-4 rounded-2xl border border-slate-800 space-y-2">
            <div className="flex items-center justify-between text-xs text-slate-400">
              <span>Descripción breve (Máx. 80 caracteres)</span>
              <button
                onClick={() => copyToClipboard(descripcionCorta, 'corta')}
                className="text-purple-400 hover:text-purple-300 flex items-center gap-1 font-semibold"
              >
                {copiedKey === 'corta' ? <Check className="w-3.5 h-3.5" /> : <Copy className="w-3.5 h-3.5" />}
                <span>{copiedKey === 'corta' ? 'Copiado' : 'Copiar'}</span>
              </button>
            </div>
            <div className="text-xs font-medium text-slate-200">{descripcionCorta}</div>
          </div>
        </div>

        <div className="bg-slate-950 p-4 rounded-2xl border border-slate-800 space-y-2">
          <div className="flex items-center justify-between text-xs text-slate-400">
            <span>Descripción completa (Optimizada con descargo independiente BCP/Yape)</span>
            <button
              onClick={() => copyToClipboard(descripcionCompleta, 'completa')}
              className="text-purple-400 hover:text-purple-300 flex items-center gap-1 font-semibold"
            >
              {copiedKey === 'completa' ? <Check className="w-3.5 h-3.5" /> : <Copy className="w-3.5 h-3.5" />}
              <span>{copiedKey === 'completa' ? 'Copiado' : 'Copiar descripción'}</span>
            </button>
          </div>
          <pre className="text-xs text-slate-300 whitespace-pre-wrap font-sans leading-relaxed max-h-60 overflow-y-auto pr-2">
            {descripcionCompleta}
          </pre>
        </div>
      </div>

      {/* 6. POLÍTICA DE PRIVACIDAD */}
      <div className="bg-slate-900/80 border border-slate-800 rounded-3xl p-6 shadow-xl space-y-4">
        <div className="flex items-center justify-between">
          <div className="flex items-center gap-2 text-emerald-400 font-bold text-sm">
            <FileText className="w-4 h-4" />
            <span>Texto de Política de Privacidad Actualizada (YapeAlDía)</span>
          </div>
          <button
            onClick={() => copyToClipboard(politicaPrivacidadNotiCobros, 'politica')}
            className="flex items-center gap-1.5 px-3 py-1.5 rounded-xl bg-slate-800 hover:bg-slate-700 text-xs font-semibold text-slate-200 transition"
          >
            {copiedKey === 'politica' ? <Check className="w-3.5 h-3.5 text-emerald-400" /> : <Copy className="w-3.5 h-3.5" />}
            <span>{copiedKey === 'politica' ? 'Copiada' : 'Copiar Política'}</span>
          </button>
        </div>

        <pre className="p-4 rounded-2xl bg-slate-950 border border-slate-800 text-slate-300 font-mono text-xs whitespace-pre-wrap leading-relaxed max-h-64 overflow-y-auto">
          {politicaPrivacidadNotiCobros}
        </pre>
      </div>
    </div>
  );
};
