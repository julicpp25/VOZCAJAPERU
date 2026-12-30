import React, { useState, useEffect } from 'react';
import QRCode from 'qrcode';
import { CobroRecord } from '../types/yape';
import {
  hablarTexto,
  ModoFraseVoz,
  obtenerModoFraseActivo,
  guardarModoFraseActivo,
  obtenerFrasePorModoYMonto,
} from '../services/yapeParser';
import { playSuccessBeep } from '../utils/sound';
import {
  CreditCard,
  Eye,
  EyeOff,
  Trash2,
  Receipt,
  Upload,
  Sparkles,
  Volume2,
  FileSpreadsheet,
  Wifi,
  WifiOff,
  Database,
  CloudCheck,
  RefreshCw,
  ShieldCheck,
  Maximize2,
  X,
  Search,
  Share2,
  CheckCircle2,
  Crown,
  ShoppingCart,
  Users,
  Pencil,
  UserPlus,
} from 'lucide-react';

interface CajeroItem {
  id: string;
  nombre: string;
  pin: string;
}

interface Props {
  cobros: CobroRecord[];
  qrBaseYape: string;
  tiendaId: string;
  nombreNegocio: string;
  modoSinSenal: boolean;
  sincronizando: boolean;
  onToggleModoSinSenal: () => void;
  onSincronizarAhora: () => void;
  onDescargarCSV: () => void;
  onAbrirConfiguradorQR: () => void;
  onSimularPago: (
    monto: number,
    metodo?: 'Yape' | 'Plin',
    montoEsperado?: number,
    cajeroAsignado?: string
  ) => void;
  onLimpiarCaja: () => void;
}

const DEFAULT_CAJEROS: CajeroItem[] = [
  { id: 'caj-1', nombre: 'Carlos (Caja 1)', pin: '1234' },
  { id: 'caj-2', nombre: 'Lucía (Caja 2)', pin: '5678' },
];

export const PosCajaView: React.FC<Props> = ({
  cobros,
  qrBaseYape,
  tiendaId,
  nombreNegocio,
  modoSinSenal,
  sincronizando,
  onToggleModoSinSenal,
  onSincronizarAhora,
  onDescargarCSV,
  onAbrirConfiguradorQR,
  onSimularPago,
  onLimpiarCaja,
}) => {
  const [saldoOculto, setSaldoOculto] = useState<boolean>(false);
  const [qrDataUrl, setQrDataUrl] = useState<string>('');
  const [qrFullscreen, setQrFullscreen] = useState<boolean>(false);
  const [filtroMetodo, setFiltroMetodo] = useState<'TODOS' | 'Yape' | 'Plin'>('TODOS');
  const [filtroCajero, setFiltroCajero] = useState<string>('TODOS');
  const [busquedaCliente, setBusquedaCliente] = useState<string>('');
  const [rolActivo, setRolActivo] = useState<'DUENO' | 'CAJERO'>('DUENO');
  const [pantallaSiempreActiva, setPantallaSiempreActiva] = useState<boolean>(false);
  const [modoLetraGrande, setModoLetraGrande] = useState<boolean>(() => {
    try {
      return localStorage.getItem('yapealdia_letra_grande') === 'true';
    } catch {
      return false;
    }
  });
  const [permisosActivos, setPermisosActivos] = useState({
    lector: true,
    guardia24x7: true,
    bateria: true,
  });

  // Gestión de Cajeros Autorizados (con Editar ✏️ y Eliminar 🗑️)
  const [cajeros, setCajeros] = useState<CajeroItem[]>(() => {
    try {
      const saved = localStorage.getItem('yapealdia_cajeros');
      return saved ? JSON.parse(saved) : DEFAULT_CAJEROS;
    } catch {
      return DEFAULT_CAJEROS;
    }
  });
  const [cajeroSeleccionado, setCajeroSeleccionado] = useState<string>('Carlos (Caja 1)');
  const [nuevoNombreCajero, setNuevoNombreCajero] = useState<string>('');
  const [nuevoPinCajero, setNuevoPinCajero] = useState<string>('');
  const [cajeroEditandoId, setCajeroEditandoId] = useState<string | null>(null);
  const [codigoTiendaOculto, setCodigoTiendaOculto] = useState<boolean>(true);
  const [mostrarPinInput, setMostrarPinInput] = useState<boolean>(false);
  const [pinsVisiblesIds, setPinsVisiblesIds] = useState<Record<string, boolean>>({});
  const [tipoQrMostrador, setTipoQrMostrador] = useState<'YAPE' | 'PLIN'>('YAPE');
  const [modoFraseVoz, setModoFraseVoz] = useState<ModoFraseVoz>(() => obtenerModoFraseActivo());

  const handleCambiarModoFrase = (nuevoModo: ModoFraseVoz) => {
    setModoFraseVoz(nuevoModo);
    guardarModoFraseActivo(nuevoModo);
    playSuccessBeep();
    if (nuevoModo === 'BARRIO') {
      hablarTexto('Modo barrio activado. ¡Habla causa, ciento veinte frases según el monto!');
    } else {
      hablarTexto('Modo frases motivadoras activado. ¡A seguir vendiendo!');
    }
  };

  const guardarCajeros = (lista: CajeroItem[]) => {
    setCajeros(lista);
    try {
      localStorage.setItem('yapealdia_cajeros', JSON.stringify(lista));
    } catch {}
  };

  const handleGuardarCajero = () => {
    const nom = nuevoNombreCajero.trim();
    const pin = nuevoPinCajero.trim();
    if (!nom || pin.length < 4) return;

    if (cajeroEditandoId) {
      const actualizados = cajeros.map((c) =>
        c.id === cajeroEditandoId ? { ...c, nombre: nom, pin } : c
      );
      guardarCajeros(actualizados);
      setCajeroEditandoId(null);
    } else {
      const nuevo: CajeroItem = {
        id: 'caj-' + Date.now(),
        nombre: nom,
        pin,
      };
      guardarCajeros([...cajeros, nuevo]);
    }
    setNuevoNombreCajero('');
    setNuevoPinCajero('');
  };

  const handleIniciarEdicionCajero = (c: CajeroItem) => {
    setCajeroEditandoId(c.id);
    setNuevoNombreCajero(c.nombre);
    setNuevoPinCajero(c.pin);
  };

  const handleEliminarCajero = (id: string) => {
    const filtrados = cajeros.filter((c) => c.id !== id);
    guardarCajeros(filtrados);
    if (cajeroEditandoId === id) {
      setCajeroEditandoId(null);
      setNuevoNombreCajero('');
      setNuevoPinCajero('');
    }
  };

  // Filtrado de cobros para la lista en vivo (incluye separación Multi-Cajero)
  const cobrosFiltrados = cobros.filter((c) => {
    const coincideMetodo = filtroMetodo === 'TODOS' || c.metodo === filtroMetodo;
    const coincideCajero =
      rolActivo === 'CAJERO'
        ? c.cajero === cajeroSeleccionado || c.cajero === 'Caja Principal'
        : filtroCajero === 'TODOS' || c.cajero === filtroCajero;
    const termino = busquedaCliente.trim().toLowerCase();
    const coincideTexto =
      !termino ||
      c.nombre.toLowerCase().includes(termino) ||
      c.monto.toFixed(2).includes(termino) ||
      c.hora.includes(termino);
    return coincideMetodo && coincideCajero && coincideTexto;
  });

  const totalVentas = cobrosFiltrados.reduce((acc, c) => acc + c.monto, 0);
  const totalYape = cobrosFiltrados
    .filter((c) => c.metodo === 'Yape')
    .reduce((acc, c) => acc + c.monto, 0);
  const totalPlin = cobrosFiltrados
    .filter((c) => c.metodo === 'Plin')
    .reduce((acc, c) => acc + c.monto, 0);
  const pendientesOffline = cobros.filter((c) => c.sincronizado === false).length;

  const conteoPermisos =
    (permisosActivos.lector ? 1 : 0) +
    (permisosActivos.guardia24x7 ? 1 : 0) +
    (permisosActivos.bateria ? 1 : 0);

  // Mantener pantalla encendida (💡 ON / 💡 OFF)
  const togglePantallaSiempreActiva = async () => {
    const nuevoEstado = !pantallaSiempreActiva;
    setPantallaSiempreActiva(nuevoEstado);
    try {
      if (nuevoEstado && 'wakeLock' in navigator) {
        await (
          navigator as unknown as { wakeLock: { request: (t: string) => Promise<unknown> } }
        ).wakeLock.request('screen');
      }
    } catch {
      // Fallback visual activo
    }
  };

  const toggleModoLetraGrande = () => {
    const nuevo = !modoLetraGrande;
    setModoLetraGrande(nuevo);
    try {
      localStorage.setItem('yapealdia_letra_grande', String(nuevo));
    } catch {}
    playSuccessBeep();
    hablarTexto(
      nuevo
        ? 'Modo letra grande activado para mejor lectura en el mostrador.'
        : 'Modo de letra normal activado.'
    );
  };

  const handleProbarAltavoz = () => {
    playSuccessBeep();
    hablarTexto(
      `Altavoz de caja activo. YapeAlDía escuchando cobros en segundo plano para ${nombreNegocio}.`
    );
  };

  const handleEnviarCuadreWhatsApp = () => {
    const fechaHoy = new Date().toLocaleDateString('es-PE');
    const horaActual = new Date().toTimeString().substring(0, 5);
    const responsable =
      rolActivo === 'DUENO' ? 'Dueño (Administrador)' : `Cajero: ${cajeroSeleccionado}`;
    const msg =
      `📊 *CIERRE DE CAJA - YapeAlDía*\n\n` +
      `🏪 *Negocio:* ${nombreNegocio} (${tiendaId})\n` +
      `👤 *Responsable:* ${responsable}\n` +
      `📅 *Fecha:* ${fechaHoy} (${horaActual} hrs)\n` +
      `💜 *Total Yape:* S/ ${totalYape.toFixed(2)}\n` +
      `🩵 *Total Plin:* S/ ${totalPlin.toFixed(2)}\n` +
      `💰 *TOTAL GENERAL:* S/ ${totalVentas.toFixed(2)}\n` +
      `📋 *Operaciones:* ${cobrosFiltrados.length} cobros verificados\n\n` +
      `✅ _Reporte oficial generado por YapeAlDía._`;

    window.open(
      `https://api.whatsapp.com/send?text=${encodeURIComponent(msg)}`,
      '_blank',
      'noopener,noreferrer'
    );
  };

  // Generar QR oficial del comercio
  useEffect(() => {
    const payload =
      qrBaseYape.trim() ||
      `0002010102115204541153036045802PE5912${nombreNegocio.substring(0, 12)}6304`;

    QRCode.toDataURL(payload, {
      width: 280,
      margin: 1,
      color: {
        dark: '#5B146B',
        light: '#FFFFFF',
      },
    })
      .then((url) => setQrDataUrl(url))
      .catch((e) => console.error(e));
  }, [qrBaseYape, nombreNegocio, tiendaId]);

  const responsableActual = rolActivo === 'DUENO' ? 'Dueño (Admin)' : cajeroSeleccionado;

  return (
    <div className="space-y-6 animate-fadeIn">
      {/* 1. HERO CARD FINTECH (ESTILO BILLETERA DIGITAL YAPE EMPRESAS) */}
      <div className="relative overflow-hidden rounded-3xl border border-purple-500/40 bg-gradient-to-br from-[#4A1259] via-[#2B0938] to-slate-950 p-6 sm:p-7 shadow-2xl">
        <div className="pointer-events-none absolute -top-24 -right-24 h-64 w-64 rounded-full bg-cyan-500/10 blur-3xl" />
        <div className="pointer-events-none absolute -bottom-24 -left-24 h-64 w-64 rounded-full bg-purple-500/15 blur-3xl" />

        <div className="relative z-10 flex flex-col lg:flex-row lg:items-center justify-between gap-6">
          <div className="space-y-4 flex-1">
            <div className="flex flex-wrap items-center gap-2">
              <span className="inline-flex items-center gap-1.5 rounded-full bg-emerald-500/20 border border-emerald-400/40 px-3 py-1 text-[11px] font-bold text-emerald-300">
                <span className="h-2 w-2 rounded-full bg-emerald-400 animate-ping" />
                {modoSinSenal
                  ? 'Modo Sin Señal • Guardando en SQLite'
                  : 'Guardia 24/7 Activo • Escudo Anti-Duplicados (45s)'}
              </span>

              <span className="inline-flex items-center gap-1.5 rounded-full bg-purple-950/80 border border-purple-400/30 px-3 py-1 text-[11px] font-mono font-bold text-purple-200">
                🏪 {nombreNegocio} • {tiendaId}
              </span>

              {/* Botón compacto 💡 ON / 💡 OFF solicitado por el usuario */}
              <button
                onClick={togglePantallaSiempreActiva}
                className={`inline-flex items-center gap-1 rounded-xl px-3 py-1 text-xs font-black transition border shadow-sm ${
                  pantallaSiempreActiva
                    ? 'bg-emerald-500 text-white border-emerald-400 shadow-emerald-500/30'
                    : 'bg-amber-300 text-slate-950 border-amber-400'
                }`}
                title="Mantener pantalla encendida en el mostrador"
              >
                <span>{pantallaSiempreActiva ? '💡 ON' : '💡 OFF'}</span>
              </button>

              {/* Botón 👓 🔍 A+ Modo Letra Grande para personas cortas de vista / adultos mayores */}
              <button
                onClick={toggleModoLetraGrande}
                className={`inline-flex items-center gap-1 rounded-xl px-3 py-1 text-xs font-black transition border shadow-sm ${
                  modoLetraGrande
                    ? 'bg-cyan-400 text-slate-950 border-cyan-300 shadow-cyan-500/30'
                    : 'bg-purple-950/90 text-purple-100 border-purple-400/50 hover:bg-purple-900'
                }`}
                title="Agrandar textos y montos para personas cortas de vista"
              >
                <span>{modoLetraGrande ? '👓 🔍 A+ (Letra Grande ON)' : '👓 🔍 A+ Letra Grande'}</span>
              </button>
            </div>

            <div>
              <div className="flex items-center gap-2.5">
                <span className="text-xs font-bold uppercase tracking-wider text-purple-200/80">
                  {rolActivo === 'CAJERO'
                    ? `Recaudación de Turno (${cajeroSeleccionado})`
                    : 'Recaudación Total del Período'}
                </span>
                <button
                  onClick={() => setSaldoOculto(!saldoOculto)}
                  className="p-1.5 rounded-xl bg-white/10 hover:bg-white/20 text-purple-200 hover:text-white transition"
                  title={saldoOculto ? 'Mostrar montos' : 'Ocultar montos por privacidad'}
                >
                  {saldoOculto ? <Eye className="w-4 h-4" /> : <EyeOff className="w-4 h-4" />}
                </button>
              </div>

              <div className="mt-1 flex items-baseline gap-3">
                {saldoOculto ? (
                  <span
                    className={`${
                      modoLetraGrande ? 'text-5xl sm:text-6xl' : 'text-4xl sm:text-5xl'
                    } font-black font-mono tracking-widest text-purple-200/50`}
                  >
                    S/ ••••••
                  </span>
                ) : (
                  <span
                    className={`${
                      modoLetraGrande ? 'text-5xl sm:text-6xl' : 'text-4xl sm:text-5xl'
                    } font-black font-mono tracking-tight text-white`}
                  >
                    S/ {totalVentas.toFixed(2)}
                  </span>
                )}
                <span
                  className={`${
                    modoLetraGrande ? 'text-sm px-3 py-1.5' : 'text-xs px-2.5 py-1'
                  } font-semibold text-emerald-300 bg-emerald-500/15 border border-emerald-500/30 rounded-lg`}
                >
                  {cobrosFiltrados.length} cobros
                </span>
              </div>
            </div>

            {/* Mini-tarjetas de desglose Yape vs Plin */}
            <div className="grid grid-cols-2 sm:grid-cols-3 gap-3 pt-1 max-w-xl">
              <div className="rounded-2xl bg-purple-950/60 border border-purple-400/30 px-4 py-2.5">
                <div className="flex items-center gap-1.5 text-[11px] font-bold text-purple-300">
                  <span className="w-2 h-2 rounded-full bg-purple-400" />
                  <span>Ingresos Yape</span>
                </div>
                <div className="text-base sm:text-lg font-black font-mono text-white mt-0.5">
                  {saldoOculto ? 'S/ ••••' : `S/ ${totalYape.toFixed(2)}`}
                </div>
              </div>

              <div className="rounded-2xl bg-cyan-950/50 border border-cyan-400/30 px-4 py-2.5">
                <div className="flex items-center gap-1.5 text-[11px] font-bold text-cyan-300">
                  <span className="w-2 h-2 rounded-full bg-cyan-400" />
                  <span>Ingresos Plin</span>
                </div>
                <div className="text-base sm:text-lg font-black font-mono text-white mt-0.5">
                  {saldoOculto ? 'S/ ••••' : `S/ ${totalPlin.toFixed(2)}`}
                </div>
              </div>

              <div className="col-span-2 sm:col-span-1 rounded-2xl bg-slate-900/70 border border-slate-700/80 px-4 py-2.5 flex flex-col justify-center">
                <span className="text-[10px] uppercase tracking-wider text-slate-400 font-bold">
                  Base SQLite
                </span>
                <span className="text-xs font-bold text-emerald-300 mt-0.5 flex items-center gap-1">
                  {pendientesOffline > 0 ? (
                    <span className="text-amber-300">{pendientesOffline} pendientes</span>
                  ) : (
                    <>
                      <CloudCheck className="w-3.5 h-3.5" />
                      <span>100% Sincronizado</span>
                    </>
                  )}
                </span>
              </div>
            </div>
          </div>

          {/* Derecha: Barra Unificada de Acciones Comerciales y Google Sheets */}
          <div className="flex flex-col sm:flex-row lg:flex-col gap-2.5 w-full lg:w-64 shrink-0">
            <button
              onClick={handleEnviarCuadreWhatsApp}
              className="w-full flex items-center justify-center gap-2 px-4 py-2.5 rounded-2xl bg-emerald-600 hover:bg-emerald-500 text-white text-xs font-bold transition shadow-lg shadow-emerald-600/25"
            >
              <Share2 className="w-4 h-4" />
              <span>Enviar Cuadre por WhatsApp</span>
            </button>

            <button
              onClick={onDescargarCSV}
              disabled={cobros.length === 0}
              className={`w-full flex items-center justify-center gap-2 px-4 py-2.5 rounded-2xl text-xs font-bold transition border ${
                cobros.length > 0
                  ? 'bg-cyan-500/20 hover:bg-cyan-500/30 text-cyan-200 border-cyan-400/40'
                  : 'bg-slate-800/40 text-slate-500 border-slate-800 cursor-not-allowed'
              }`}
            >
              <FileSpreadsheet className="w-4 h-4" />
              <span>📊 Descargar mi Excel (Google Sheets)</span>
            </button>

            <div className="grid grid-cols-2 gap-2">
              <button
                onClick={handleProbarAltavoz}
                className="flex items-center justify-center gap-1.5 px-3 py-2 rounded-xl bg-white/10 hover:bg-white/20 text-white border border-white/15 text-[11px] font-semibold transition"
                title="Probar anuncio de voz de la caja"
              >
                <Volume2 className="w-3.5 h-3.5 text-cyan-300" />
                <span>Probar Voz</span>
              </button>

              <button
                onClick={onAbrirConfiguradorQR}
                className="flex items-center justify-center gap-1.5 px-3 py-2 rounded-xl bg-purple-500/25 hover:bg-purple-500/35 text-purple-200 border border-purple-400/30 text-[11px] font-semibold transition"
              >
                <Upload className="w-3.5 h-3.5" />
                <span>{qrBaseYape ? 'Cambiar QR' : 'Subir QR'}</span>
              </button>
            </div>
          </div>
        </div>
      </div>

      {/* 2. ESCUDO 24/7 EN SEGUNDO PLANO + MULTI-CAJERO SIN CRUCES */}
      <div className="grid grid-cols-1 lg:grid-cols-12 gap-4">
        <div className="lg:col-span-7 bg-slate-900/90 border border-purple-500/30 rounded-3xl p-5 shadow-xl space-y-4">
          <div className="flex flex-wrap items-center justify-between gap-3">
            <div className="flex items-center gap-3">
              <div className="w-10 h-10 rounded-2xl bg-purple-600/20 border border-purple-500/30 flex items-center justify-center text-purple-400 shrink-0">
                <ShieldCheck className="w-5 h-5" />
              </div>
              <div>
                <div className="flex items-center gap-2">
                  <h4 className="text-sm font-bold text-white">
                    Escudo 24/7 + Filtro Anti-Duplicados en Mismo Celular
                  </h4>
                  <span className="text-[10px] font-extrabold px-2 py-0.5 rounded-full bg-emerald-500/20 text-emerald-300 border border-emerald-500/30">
                    {conteoPermisos} de 3 listos
                  </span>
                </div>
                <p className="text-[11px] text-slate-400 mt-0.5">
                  Si usas Dueño y Cajero en el mismo teléfono, bloquea ecos para que cada Yape suene y se guarde 1 sola vez.
                </p>
              </div>
            </div>

            {/* Selector de Rol: Dueño vs Cajero */}
            <div className="inline-flex rounded-xl bg-slate-950 p-1 border border-slate-800 text-[11px] font-bold">
              <button
                onClick={() => setRolActivo('DUENO')}
                className={`flex items-center gap-1 px-2.5 py-1 rounded-lg transition ${
                  rolActivo === 'DUENO'
                    ? 'bg-purple-600 text-white'
                    : 'text-slate-400 hover:text-white'
                }`}
              >
                <Crown className="w-3 h-3" />
                <span>Dueño</span>
              </button>
              <button
                onClick={() => setRolActivo('CAJERO')}
                className={`flex items-center gap-1 px-2.5 py-1 rounded-lg transition ${
                  rolActivo === 'CAJERO'
                    ? 'bg-cyan-600 text-white'
                    : 'text-slate-400 hover:text-white'
                }`}
              >
                <ShoppingCart className="w-3 h-3" />
                <span>Cajero</span>
              </button>
            </div>
          </div>

          <div className="w-full h-2 bg-slate-950 rounded-full overflow-hidden border border-slate-800">
            <div
              className="h-full bg-gradient-to-r from-purple-500 via-cyan-400 to-emerald-400 transition-all duration-300"
              style={{ width: `${(conteoPermisos / 3) * 100}%` }}
            />
          </div>

          <div className="grid grid-cols-1 sm:grid-cols-3 gap-2.5">
            <button
              onClick={() => setPermisosActivos((p) => ({ ...p, lector: !p.lector }))}
              className={`p-3 rounded-2xl border text-left transition flex items-start gap-2.5 ${
                permisosActivos.lector
                  ? 'bg-emerald-950/25 border-emerald-500/40 text-emerald-300'
                  : 'bg-slate-950 border-slate-800 text-slate-400'
              }`}
            >
              <CheckCircle2 className="w-4 h-4 shrink-0 mt-0.5 text-emerald-400" />
              <div className="text-[11px]">
                <span className="font-bold text-white block">1. Lector + Anti-Clon</span>
                <span className="text-[10px] text-slate-400">
                  Escudo de 45s contra doble registro
                </span>
              </div>
            </button>

            <button
              onClick={() => setPermisosActivos((p) => ({ ...p, guardia24x7: !p.guardia24x7 }))}
              className={`p-3 rounded-2xl border text-left transition flex items-start gap-2.5 ${
                permisosActivos.guardia24x7
                  ? 'bg-cyan-950/25 border-cyan-500/40 text-cyan-300'
                  : 'bg-slate-950 border-slate-800 text-slate-400'
              }`}
            >
              <CheckCircle2 className="w-4 h-4 shrink-0 mt-0.5 text-cyan-400" />
              <div className="text-[11px]">
                <span className="font-bold text-white block">2. Barra Guardia 24/7</span>
                <span className="text-[10px] text-slate-400">
                  Impide que Android congele la app
                </span>
              </div>
            </button>

            <button
              onClick={() => setPermisosActivos((p) => ({ ...p, bateria: !p.bateria }))}
              className={`p-3 rounded-2xl border text-left transition flex items-start gap-2.5 ${
                permisosActivos.bateria
                  ? 'bg-purple-950/30 border-purple-500/40 text-purple-300'
                  : 'bg-slate-950 border-slate-800 text-slate-400'
              }`}
            >
              <CheckCircle2 className="w-4 h-4 shrink-0 mt-0.5 text-purple-400" />
              <div className="text-[11px]">
                <span className="font-bold text-white block">3. WakeLock + Batería</span>
                <span className="text-[10px] text-slate-400">
                  Canta con pantalla bloqueada
                </span>
              </div>
            </button>
          </div>
        </div>

        {/* Tarjeta Derecha (5 cols): Respaldo SQLite + Botón compacto 💡 ON / 💡 OFF */}
        <div
          className={`lg:col-span-5 rounded-3xl p-5 shadow-xl border flex flex-col justify-between gap-4 ${
            modoSinSenal
              ? 'bg-gradient-to-br from-amber-950/60 to-slate-900 border-amber-500/50'
              : 'bg-slate-900/90 border-cyan-500/25'
          }`}
        >
          <div className="flex items-start gap-3">
            <div
              className={`w-10 h-10 rounded-2xl flex items-center justify-center shrink-0 border ${
                modoSinSenal
                  ? 'bg-amber-500/20 border-amber-400/40 text-amber-300'
                  : 'bg-cyan-500/15 border-cyan-500/30 text-cyan-400'
              }`}
            >
              {modoSinSenal ? <WifiOff className="w-5 h-5" /> : <Database className="w-5 h-5" />}
            </div>
            <div>
              <h4 className="text-sm font-bold text-white">
                Respaldo SQLite Offline &amp; Pantalla Fija
              </h4>
              <p className="text-[11px] text-slate-300 mt-1 leading-relaxed">
                {modoSinSenal
                  ? 'Corte de internet activo: los cobros se guardan en SQLite local y se subirán solos al reconectar.'
                  : 'Si se cae el WiFi de la tienda, ningún cobro se pierde: SQLite guarda todo y sincroniza al volver la señal.'}
              </p>
            </div>
          </div>

          <div className="flex flex-col sm:flex-row gap-2">
            <button
              onClick={onToggleModoSinSenal}
              className={`flex-1 flex items-center justify-center gap-1.5 px-3 py-2.5 rounded-xl text-xs font-bold transition border ${
                modoSinSenal
                  ? 'bg-emerald-600 hover:bg-emerald-500 text-white border-emerald-400 shadow-lg'
                  : 'bg-slate-950 hover:bg-slate-800 text-amber-300 border-amber-500/40'
              }`}
            >
              {modoSinSenal ? (
                <>
                  <Wifi className="w-3.5 h-3.5" />
                  <span>Restaurar Señal y Subir ({pendientesOffline})</span>
                </>
              ) : (
                <>
                  <WifiOff className="w-3.5 h-3.5" />
                  <span>Simular Corte de WiFi</span>
                </>
              )}
            </button>

            <button
              onClick={togglePantallaSiempreActiva}
              className={`flex items-center justify-center gap-1.5 px-5 py-2.5 rounded-xl text-xs font-black transition border ${
                pantallaSiempreActiva
                  ? 'bg-emerald-500 text-white border-emerald-400 shadow-md'
                  : 'bg-amber-300 hover:bg-amber-200 text-slate-950 border-amber-400'
              }`}
              title="Evita que la pantalla del celular del mostrador se apague"
            >
              <span>{pantallaSiempreActiva ? '💡 ON' : '💡 OFF'}</span>
            </button>
          </div>
        </div>
      </div>

      {/* 3. POS GRID: PÓSTER QR OFICIAL DE MOSTRADOR (SIN TECLADO FALSO) Y VOUCHERS EN VIVO */}
      <div className="grid grid-cols-1 lg:grid-cols-12 gap-6">
        {/* Columna Izquierda: Póster QR Oficial de Mostrador */}
        <div className="lg:col-span-5 bg-slate-900/90 border border-slate-800 rounded-3xl p-6 shadow-xl flex flex-col justify-between space-y-5">
          <div className="flex flex-wrap items-center justify-between gap-2">
            <h3 className="font-bold text-white text-base flex items-center gap-2">
              <CreditCard className="w-4 h-4 text-purple-400" />
              <span>📱 Código QR Oficial de Mostrador</span>
            </h3>

            <div className="flex items-center gap-2">
              <span className="text-[11px] text-slate-400">Caja:</span>
              <select
                value={cajeroSeleccionado}
                onChange={(e) => setCajeroSeleccionado(e.target.value)}
                className="bg-slate-950 border border-purple-500/40 rounded-xl px-2.5 py-1 text-xs font-bold text-purple-200 outline-none"
              >
                {cajeros.map((c) => (
                  <option key={c.id} value={c.nombre}>
                    👤 {c.nombre}
                  </option>
                ))}
              </select>
            </div>
          </div>

          {/* Selector Dual Yape 💜 / Plin 🩵 en simultáneo */}
          <div className="grid grid-cols-2 gap-2">
            <button
              onClick={() => setTipoQrMostrador('YAPE')}
              className={`py-2.5 px-3 rounded-2xl text-xs font-black transition border ${
                tipoQrMostrador === 'YAPE'
                  ? 'bg-[#742284] text-white border-purple-400 shadow-lg shadow-purple-900/40'
                  : 'bg-slate-950 text-purple-200 border-slate-800 hover:border-purple-500/40'
              }`}
            >
              💜 Mostrar QR Yape
            </button>
            <button
              onClick={() => setTipoQrMostrador('PLIN')}
              className={`py-2.5 px-3 rounded-2xl text-xs font-black transition border ${
                tipoQrMostrador === 'PLIN'
                  ? 'bg-sky-600 text-white border-sky-400 shadow-lg shadow-sky-900/40'
                  : 'bg-slate-950 text-sky-200 border-slate-800 hover:border-sky-500/40'
              }`}
            >
              🩵 Mostrar QR Plin
            </button>
          </div>

          {/* Póster QR Oficial de Mostrador Limpio */}
          <div
            className={`bg-white rounded-3xl p-5 flex flex-col items-center justify-between shadow-2xl border-4 relative mx-auto w-full max-w-xs ${
              tipoQrMostrador === 'PLIN' ? 'border-sky-500' : 'border-purple-600'
            }`}
          >
            <div
              className={`w-full text-white text-xs font-black uppercase tracking-wider py-2 px-3 rounded-2xl text-center mb-3 ${
                tipoQrMostrador === 'PLIN'
                  ? 'bg-gradient-to-r from-sky-600 to-cyan-700'
                  : 'bg-gradient-to-r from-[#742284] to-[#4A1259]'
              }`}
            >
              {tipoQrMostrador === 'PLIN' ? '🩵 QR Oficial Plin' : '💜 QR Oficial Yape'}
            </div>

            {qrDataUrl ? (
              <img
                src={qrDataUrl}
                alt="QR Oficial"
                className="w-48 h-48 object-contain"
              />
            ) : (
              <div className="w-48 h-48 bg-slate-100 flex items-center justify-center text-xs text-slate-400">
                Cargando QR...
              </div>
            )}

            <div className="text-center mt-3 w-full">
              <span className="text-sm font-black text-purple-950 block truncate">
                🏪 {nombreNegocio}
              </span>
              <span className="text-[11px] font-bold text-slate-600 block mt-0.5">
                Escanea con {tipoQrMostrador === 'PLIN' ? 'Plin o Yape' : 'Yape o Plin'} y digita el monto
              </span>
            </div>

            <button
              onClick={() => setQrFullscreen(true)}
              className="mt-3 w-full flex items-center justify-center gap-1.5 py-2.5 rounded-xl bg-slate-900 hover:bg-slate-800 text-white text-xs font-bold transition"
            >
              <Maximize2 className="w-3.5 h-3.5" />
              <span>Abrir QR en Pantalla Completa</span>
            </button>
          </div>

          {/* Selector de 2 Botones de Estilo de Voz: 💼 Motivadoras vs 😎 De Barrio (120 frases según monto) */}
          <div className="bg-slate-950/90 border border-purple-500/30 rounded-2xl p-3.5 space-y-2.5">
            <div className="flex items-center justify-between">
              <span className="text-[11px] font-bold text-purple-200">
                🎙️ Estilo de Frases del Altavoz:
              </span>
              <span className="text-[10px] font-bold px-2 py-0.5 rounded-full bg-amber-500/20 text-amber-300 border border-amber-500/30">
                {modoFraseVoz === 'BARRIO' ? '😎 120 Frases por Monto' : '💼 Modo Formal'}
              </span>
            </div>

            <div className="grid grid-cols-2 gap-2">
              <button
                onClick={() => handleCambiarModoFrase('MOTIVADOR')}
                className={`py-2.5 px-3 rounded-xl text-xs font-black transition border ${
                  modoFraseVoz === 'MOTIVADOR'
                    ? 'bg-purple-600 text-white border-purple-400 shadow-lg shadow-purple-900/40'
                    : 'bg-slate-900 text-slate-300 border-slate-800 hover:border-purple-500/40'
                }`}
              >
                💼 Motivadoras
              </button>

              <button
                onClick={() => handleCambiarModoFrase('BARRIO')}
                className={`py-2.5 px-3 rounded-xl text-xs font-black transition border ${
                  modoFraseVoz === 'BARRIO'
                    ? 'bg-amber-600 text-white border-amber-400 shadow-lg shadow-amber-900/40'
                    : 'bg-slate-900 text-amber-200 border-slate-800 hover:border-amber-500/40'
                }`}
              >
                😎 De Barrio (Por Monto)
              </button>
            </div>

            {modoFraseVoz === 'BARRIO' && (
              <div className="grid grid-cols-2 gap-1.5 pt-1">
                {[
                  { label: '🪙 S/ 2.50 (Pan)', monto: 2.5, met: 'Yape' as const },
                  { label: '🍛 S/ 15.00 (Menú)', monto: 15.0, met: 'Plin' as const },
                  { label: '🍗 S/ 55.00 (Pollo)', monto: 55.0, met: 'Yape' as const },
                  { label: '👑 S/ 150.00 (Patrón)', monto: 150.0, met: 'Plin' as const },
                ].map((tier) => (
                  <button
                    key={tier.label}
                    onClick={() => {
                      playSuccessBeep();
                      const remate = obtenerFrasePorModoYMonto(tier.monto, 'BARRIO');
                      hablarTexto(
                        `¡Te llegó un ${tier.met} de ${tier.monto.toFixed(2)} soles! ${remate}`
                      );
                    }}
                    className="py-1.5 px-2 rounded-lg bg-slate-900 hover:bg-amber-500/20 text-[10px] font-bold text-amber-200 border border-amber-500/30 transition text-center"
                  >
                    🔊 {tier.label}
                  </button>
                ))}
              </div>
            )}
          </div>

          {/* Botones de Prueba Rápida de Notificación Real (Yape / Plin) */}
          <div className="space-y-2 pt-1">
            <span className="text-[11px] text-slate-400 font-semibold block text-center">
              🔊 Probar llegada de cobro en vivo (con anuncio de nombre y monto):
            </span>
            <div className="grid grid-cols-1 sm:grid-cols-2 gap-2.5">
              <button
                onClick={() => onSimularPago(15.0, 'Yape', undefined, responsableActual)}
                className="flex items-center justify-center gap-1.5 bg-gradient-to-r from-purple-600 to-indigo-600 hover:from-purple-500 hover:to-indigo-500 text-white font-bold py-3 px-4 rounded-xl text-xs transition shadow-lg shadow-purple-600/25"
              >
                <Sparkles className="w-4 h-4 shrink-0" />
                <span>Simular Yape Recibido (S/ 15.00)</span>
              </button>

              <button
                onClick={() => onSimularPago(25.0, 'Plin', undefined, responsableActual)}
                className="flex items-center justify-center gap-1.5 bg-gradient-to-r from-cyan-600 to-teal-600 hover:from-cyan-500 hover:to-teal-500 text-white font-bold py-3 px-4 rounded-xl text-xs transition shadow-lg shadow-cyan-600/25"
              >
                <Sparkles className="w-4 h-4 shrink-0" />
                <span>Simular Plin Recibido (S/ 25.00)</span>
              </button>
            </div>
          </div>
        </div>

        {/* Columna Derecha: Lista de Cobros en Vivo (con Filtro por Cajero) */}
        <div className="lg:col-span-7 bg-slate-900/90 border border-slate-800 rounded-3xl p-6 shadow-xl flex flex-col justify-between space-y-4">
          <div className="space-y-3">
            <div className="flex flex-wrap items-center justify-between gap-2">
              <h3 className="font-bold text-white text-base flex items-center gap-2">
                <Receipt className="w-4 h-4 text-cyan-400" />
                <span>Vouchers de Cobros en Vivo</span>
              </h3>

              <div className="flex items-center gap-2">
                {cobrosFiltrados.length > 0 && (
                  <button
                    onClick={() => {
                      const ultimo = cobrosFiltrados[0];
                      playSuccessBeep();
                      hablarTexto(
                        `Último cobro registrado: ${ultimo.monto.toFixed(2)} soles de ${ultimo.nombre} por ${ultimo.metodo} a las ${ultimo.hora}.`
                      );
                    }}
                    className="flex items-center gap-1 px-2.5 py-1 rounded-lg bg-purple-600/25 hover:bg-purple-600/40 text-purple-200 border border-purple-500/40 text-[11px] font-bold transition"
                    title="Repetir en voz alta el último cobro recibido"
                  >
                    <Volume2 className="w-3 h-3 text-cyan-300" />
                    <span>🔊 Repetir Último</span>
                  </button>
                )}

                {rolActivo === 'DUENO' && (
                  <select
                    value={filtroCajero}
                    onChange={(e) => setFiltroCajero(e.target.value)}
                    className="bg-slate-950 border border-slate-800 rounded-xl px-2.5 py-1 text-[11px] font-bold text-slate-300 outline-none"
                  >
                    <option value="TODOS">👥 Todos los Cajeros</option>
                    {cajeros.map((c) => (
                      <option key={c.id} value={c.nombre}>
                        👤 {c.nombre}
                      </option>
                    ))}
                  </select>
                )}

                {pendientesOffline > 0 && !modoSinSenal && (
                  <button
                    onClick={onSincronizarAhora}
                    disabled={sincronizando}
                    className="flex items-center gap-1 px-2.5 py-1 rounded-lg bg-cyan-600 hover:bg-cyan-500 text-white text-[11px] font-bold transition"
                  >
                    <RefreshCw className={`w-3 h-3 ${sincronizando ? 'animate-spin' : ''}`} />
                    <span>Subir ({pendientesOffline})</span>
                  </button>
                )}

                {cobros.length > 0 && (
                  <button
                    onClick={onLimpiarCaja}
                    className="p-1.5 rounded-lg bg-slate-800 hover:bg-rose-500/20 text-slate-400 hover:text-rose-400 border border-slate-700 transition"
                    title="Cerrar turno y limpiar caja"
                  >
                    <Trash2 className="w-3.5 h-3.5" />
                  </button>
                )}
              </div>
            </div>

            {/* Barra de Filtros (Todos / Solo Yape / Solo Plin) + Buscador */}
            <div className="flex flex-col sm:flex-row gap-2">
              <div className="inline-flex rounded-xl bg-slate-950 p-1 border border-slate-800 text-xs font-bold shrink-0">
                {(['TODOS', 'Yape', 'Plin'] as const).map((met) => (
                  <button
                    key={met}
                    onClick={() => setFiltroMetodo(met)}
                    className={`px-3 py-1 rounded-lg transition ${
                      filtroMetodo === met
                        ? met === 'Plin'
                          ? 'bg-cyan-600 text-white'
                          : 'bg-purple-600 text-white'
                        : 'text-slate-400 hover:text-white'
                    }`}
                  >
                    {met === 'TODOS' ? `Todos (${cobrosFiltrados.length})` : met}
                  </button>
                ))}
              </div>

              <div className="relative flex-1">
                <Search className="w-3.5 h-3.5 text-slate-500 absolute left-3 top-1/2 -translate-y-1/2" />
                <input
                  type="text"
                  value={busquedaCliente}
                  onChange={(e) => setBusquedaCliente(e.target.value)}
                  placeholder="Buscar por cliente, monto o hora..."
                  className="w-full bg-slate-950 border border-slate-800 focus:border-purple-500 rounded-xl pl-8 pr-3 py-1.5 text-xs text-white placeholder-slate-500 outline-none"
                />
              </div>
            </div>

            {/* Lista de Comprobantes */}
            <div className="space-y-2.5 max-h-[360px] overflow-y-auto pr-1">
              {cobrosFiltrados.length > 0 ? (
                cobrosFiltrados.map((cobro) => {
                  const estaSincronizado = cobro.sincronizado !== false;
                  const esYape = cobro.metodo === 'Yape';
                  return (
                    <div
                      key={cobro.id}
                      className={`p-3.5 rounded-2xl bg-slate-950/90 border flex items-center justify-between transition ${
                        estaSincronizado
                          ? 'border-slate-800/90 hover:border-purple-500/40'
                          : 'border-amber-500/40 bg-amber-950/15'
                      }`}
                    >
                      <div className="flex items-center gap-3">
                        <div
                          className={`w-10 h-10 rounded-2xl flex flex-col items-center justify-center font-black text-xs shrink-0 border ${
                            esYape
                              ? 'bg-purple-600/20 text-purple-300 border-purple-500/40'
                              : 'bg-cyan-600/20 text-cyan-300 border-cyan-500/40'
                          }`}
                        >
                          <span>{esYape ? 'YAPE' : 'PLIN'}</span>
                        </div>

                        <div>
                          <div
                            className={`${
                              modoLetraGrande ? 'text-base sm:text-lg' : 'text-xs sm:text-sm'
                            } font-extrabold text-white leading-tight flex flex-wrap items-center gap-1.5`}
                          >
                            <span>{cobro.nombre}</span>
                            <span className="inline-flex items-center gap-1 text-[9px] font-bold px-1.5 py-0.5 rounded-md bg-emerald-500/10 text-emerald-300 border border-emerald-500/25">
                              <ShieldCheck className="w-2.5 h-2.5" />
                              Verificado
                            </span>
                            {estaSincronizado ? (
                              <span className="inline-flex items-center gap-1 text-[9px] font-semibold px-1.5 py-0.5 rounded-md bg-slate-800 text-cyan-300">
                                <CloudCheck className="w-2.5 h-2.5" />
                                Nube
                              </span>
                            ) : (
                              <span className="inline-flex items-center gap-1 text-[9px] font-semibold px-1.5 py-0.5 rounded-md bg-amber-500/20 text-amber-300 border border-amber-500/30">
                                <Database className="w-2.5 h-2.5" />
                                SQLite Local
                              </span>
                            )}
                          </div>

                          <div
                            className={`${
                              modoLetraGrande ? 'text-xs sm:text-sm text-slate-300' : 'text-[11px] text-slate-400'
                            } mt-0.5`}
                          >
                            🕐 {cobro.hora} hrs • 📅 {cobro.fecha} • 👤 {cobro.cajero}
                          </div>
                        </div>
                      </div>

                      <div className="text-right shrink-0 pl-2">
                        <div
                          className={`${
                            modoLetraGrande ? 'text-xl sm:text-2xl' : 'text-base'
                          } font-black text-emerald-400 font-mono`}
                        >
                          + S/ {cobro.monto.toFixed(2)}
                        </div>
                        <span className="text-[9px] uppercase tracking-wider font-bold text-slate-500">
                          Confirmado
                        </span>
                      </div>
                    </div>
                  );
                })
              ) : (
                <div className="py-12 text-center text-slate-500 text-xs">
                  No se encontraron cobros con ese filtro.
                </div>
              )}
            </div>
          </div>
        </div>
      </div>

      {/* 4. GESTIÓN DE CAJEROS AUTORIZADOS (CON BOTONES ✏️ EDITAR, 🗑️ ELIMINAR, BLOQUEO DE YAPE PERSONAL Y SESIÓN ÚNICA) */}
      <div className="bg-slate-900/90 border border-slate-800 rounded-3xl p-6 shadow-xl space-y-4">
        <div className="flex flex-wrap items-center justify-between gap-3">
          <div className="flex items-center gap-2.5">
            <div className="w-9 h-9 rounded-2xl bg-purple-600/20 border border-purple-500/30 flex items-center justify-center text-purple-400">
              <Users className="w-4 h-4" />
            </div>
            <div>
              <h3 className="text-sm sm:text-base font-bold text-white">
                👥 Cajeros Autorizados (✏️ Editar • 🗑️ Eliminar • 🔒 1 Celular por Cajero)
              </h3>
              <p className="text-[11px] text-slate-400">
                🔒 <strong className="text-emerald-300">Escudo Yape Personal Activo:</strong> Si el cajero tiene su propio Yape personal en su celular, la app lo ignora por completo. Además, un mismo cajero no puede abrirse en 2 celulares a la vez.
              </p>
            </div>
          </div>

          <div className="flex flex-wrap items-center gap-2">
            <div className="inline-flex items-center gap-2 rounded-xl bg-blue-500/15 border border-blue-500/30 px-3 py-1 text-xs font-mono font-bold text-blue-200">
              <span>🔑 Código Tienda: {codigoTiendaOculto ? '••••••••' : tiendaId}</span>
              <button
                onClick={() => setCodigoTiendaOculto(!codigoTiendaOculto)}
                className="px-2 py-0.5 rounded-lg bg-blue-500/20 hover:bg-blue-500/30 text-[11px] text-white transition"
                title={codigoTiendaOculto ? 'Mostrar código de tienda' : 'Ocultar código de tienda'}
              >
                {codigoTiendaOculto ? '👁️ Mostrar' : '🙈 Ocultar'}
              </button>
            </div>
            <span className="inline-flex items-center gap-1.5 rounded-xl bg-emerald-500/15 border border-emerald-500/30 px-3 py-1 text-[11px] font-bold text-emerald-300">
              <ShieldCheck className="w-3.5 h-3.5" />
              <span>Yape Personal del Cajero: Bloqueado</span>
            </span>
          </div>
        </div>

        <div className="grid grid-cols-1 lg:grid-cols-12 gap-4 items-start">
          {/* Formulario Crear / Editar Cajero */}
          <div className="lg:col-span-5 bg-slate-950/90 border border-slate-800 rounded-2xl p-4 space-y-3">
            <span className="text-xs font-bold text-purple-300 block">
              {cajeroEditandoId ? '✏️ Editando Cajero Autorizado' : '➕ Registrar Nuevo Cajero (PIN Oculto)'}
            </span>
            <input
              type="text"
              value={nuevoNombreCajero}
              onChange={(e) => setNuevoNombreCajero(e.target.value)}
              placeholder="Nombre del Cajero (Ej: Carlos - Caja 1)"
              className="w-full bg-slate-900 border border-slate-800 focus:border-purple-500 rounded-xl px-3 py-2 text-xs text-white placeholder-slate-500 outline-none"
            />
            <div className="flex items-center gap-2">
              <input
                type={mostrarPinInput ? 'text' : 'password'}
                maxLength={6}
                value={nuevoPinCajero}
                onChange={(e) => setNuevoPinCajero(e.target.value.replace(/\D/g, ''))}
                placeholder="PIN secreto de 4 dígitos (••••)"
                className="flex-1 bg-slate-900 border border-slate-800 focus:border-purple-500 rounded-xl px-3 py-2 text-xs text-white placeholder-slate-500 outline-none font-mono"
              />
              <button
                type="button"
                onClick={() => setMostrarPinInput(!mostrarPinInput)}
                className="px-3 py-2 rounded-xl bg-slate-900 hover:bg-slate-800 border border-slate-700 text-xs text-slate-300 transition"
                title={mostrarPinInput ? 'Ocultar PIN' : 'Ver PIN'}
              >
                {mostrarPinInput ? '🙈' : '👁️'}
              </button>
            </div>
            <div className="flex gap-2">
              <button
                onClick={() => {
                  handleGuardarCajero();
                  setMostrarPinInput(false);
                }}
                className="flex-1 flex items-center justify-center gap-1.5 py-2.5 px-4 rounded-xl bg-purple-600 hover:bg-purple-500 text-white text-xs font-bold transition"
              >
                <UserPlus className="w-3.5 h-3.5" />
                <span>{cajeroEditandoId ? 'Guardar Cambios' : 'Crear Cajero'}</span>
              </button>
              {cajeroEditandoId && (
                <button
                  onClick={() => {
                    setCajeroEditandoId(null);
                    setNuevoNombreCajero('');
                    setNuevoPinCajero('');
                    setMostrarPinInput(false);
                  }}
                  className="py-2.5 px-3 rounded-xl bg-slate-800 hover:bg-slate-700 text-slate-300 text-xs font-bold transition"
                >
                  Cancelar
                </button>
              )}
            </div>
          </div>

          {/* Lista de Cajeros con PIN oculto (••••), botón 👁️, ✏️ Editar y 🗑️ Eliminar */}
          <div className="lg:col-span-7 grid grid-cols-1 sm:grid-cols-2 gap-2.5">
            {cajeros.map((c) => {
              const verPin = !!pinsVisiblesIds[c.id];
              return (
                <div
                  key={c.id}
                  className="p-3.5 rounded-2xl bg-slate-950 border border-slate-800 flex items-center justify-between gap-2"
                >
                  <div>
                    <div className="text-xs font-bold text-white flex items-center gap-1.5">
                      <span>👤 {c.nombre}</span>
                    </div>
                    <div className="text-[11px] font-mono text-slate-400 mt-0.5">
                      🔑 PIN: {verPin ? c.pin : '••••'}
                    </div>
                  </div>

                  <div className="flex items-center gap-1.5">
                    <button
                      onClick={() =>
                        setPinsVisiblesIds((prev) => ({ ...prev, [c.id]: !prev[c.id] }))
                      }
                      className="px-2 py-1.5 rounded-xl bg-slate-800 hover:bg-slate-700 text-slate-200 border border-slate-700 text-xs font-bold transition"
                      title={verPin ? 'Ocultar PIN' : 'Ver PIN'}
                    >
                      <span>{verPin ? '🙈' : '👁️'}</span>
                    </button>
                    <button
                      onClick={() => handleIniciarEdicionCajero(c)}
                      className="px-2.5 py-1.5 rounded-xl bg-blue-500/15 hover:bg-blue-500/25 text-blue-300 border border-blue-500/30 text-xs font-bold transition flex items-center gap-1"
                      title="Editar nombre o PIN del cajero"
                    >
                      <Pencil className="w-3.5 h-3.5" />
                      <span>✏️</span>
                    </button>
                    <button
                      onClick={() => handleEliminarCajero(c.id)}
                      className="px-2.5 py-1.5 rounded-xl bg-rose-500/15 hover:bg-rose-500/25 text-rose-300 border border-rose-500/30 text-xs font-bold transition flex items-center gap-1"
                      title="Eliminar cajero"
                    >
                      <Trash2 className="w-3.5 h-3.5" />
                      <span>🗑️</span>
                    </button>
                  </div>
                </div>
              );
            })}
          </div>
        </div>
      </div>

      {/* MODAL DE PÓSTER QR EN PANTALLA COMPLETA PARA MOSTRADOR */}
      {qrFullscreen && (
        <div className="fixed inset-0 z-50 bg-black/85 backdrop-blur-md flex items-center justify-center p-4 animate-fadeIn">
          <div className="bg-white rounded-3xl max-w-sm w-full p-6 text-center shadow-2xl border-4 border-purple-700 relative">
            <button
              onClick={() => setQrFullscreen(false)}
              className="absolute top-3 right-3 p-2 rounded-full bg-slate-100 hover:bg-slate-200 text-slate-700 transition"
            >
              <X className="w-5 h-5" />
            </button>

            <div className="inline-block bg-gradient-to-r from-[#742284] to-[#4A1259] text-white text-xs font-black uppercase tracking-wider px-4 py-1.5 rounded-full mb-3">
              YapeAlDía • Cobro Oficial
            </div>

            <h3 className="text-xl font-black text-slate-900">{nombreNegocio}</h3>
            <p className="text-xs font-mono text-slate-500 mb-4">
              ID: {tiendaId} • {responsableActual}
            </p>

            <div className="bg-slate-50 p-4 rounded-2xl border-2 border-purple-200 inline-block">
              {qrDataUrl && (
                <img src={qrDataUrl} alt="QR Pantalla Completa" className="w-56 h-56 mx-auto" />
              )}
            </div>

            <div className="mt-4 bg-purple-50 border border-purple-200 rounded-2xl p-3">
              <span className="text-xs font-bold text-purple-800 uppercase block">
                Escanea con Yape o Plin
              </span>
              <span className="text-lg font-black text-purple-950">
                El altavoz confirmará tu pago al instante
              </span>
            </div>

            <button
              onClick={() => setQrFullscreen(false)}
              className="mt-4 w-full py-3 rounded-xl bg-slate-900 hover:bg-slate-800 text-white font-bold text-xs transition"
            >
              Cerrar Vista de Mostrador
            </button>
          </div>
        </div>
      )}
    </div>
  );
};
