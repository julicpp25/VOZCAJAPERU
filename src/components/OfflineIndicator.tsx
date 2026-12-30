import React from 'react';
import { useOnlineStatus } from '../hooks/useOnlineStatus';
import { WifiOff, Database, RefreshCw } from 'lucide-react';

interface Props {
  modoSinSenalSimulado?: boolean;
  pendientesCount?: number;
  sincronizando?: boolean;
  onReconectarYSubir?: () => void;
}

export const OfflineIndicator: React.FC<Props> = ({
  modoSinSenalSimulado = false,
  pendientesCount = 0,
  sincronizando = false,
  onReconectarYSubir,
}) => {
  const isBrowserOnline = useOnlineStatus();
  const sinConexion = !isBrowserOnline || modoSinSenalSimulado;

  if (!sinConexion && pendientesCount === 0 && !sincronizando) return null;

  return (
    <div className="fixed bottom-4 left-4 right-4 sm:right-auto z-50 flex flex-wrap items-center gap-3 rounded-2xl bg-slate-900/95 border border-amber-500/50 backdrop-blur-md px-4 py-3 text-xs font-semibold text-white shadow-2xl ring-1 ring-amber-400/20 animate-fadeIn">
      {sincronizando ? (
        <>
          <RefreshCw className="w-4 h-4 text-cyan-400 animate-spin shrink-0" />
          <span>
            Sincronizando <strong className="text-cyan-300">{pendientesCount}</strong> cobro(s) de SQLite local con la nube...
          </span>
        </>
      ) : sinConexion ? (
        <>
          <div className="w-8 h-8 rounded-xl bg-amber-500/20 border border-amber-400/40 flex items-center justify-center text-amber-300 shrink-0">
            <WifiOff className="w-4 h-4" />
          </div>
          <div>
            <div className="font-bold text-amber-300 flex items-center gap-1.5">
              <span>Modo Sin Señal Activo (Respaldo SQLite Local)</span>
            </div>
            <div className="text-[11px] text-slate-300">
              {pendientesCount > 0 ? (
                <span>
                  <strong className="text-white">{pendientesCount} cobro(s)</strong> guardados en memoria local listos para subir cuando vuelva el internet.
                </span>
              ) : (
                <span>Los nuevos cobros se guardarán en SQLite local sin perder ninguna venta.</span>
              )}
            </div>
          </div>
          {modoSinSenalSimulado && onReconectarYSubir && (
            <button
              onClick={onReconectarYSubir}
              className="ml-auto px-3 py-1.5 rounded-xl bg-emerald-600 hover:bg-emerald-500 text-white text-[11px] font-bold transition shadow-md"
            >
              Restaurar Señal y Sincronizar ☁️
            </button>
          )}
        </>
      ) : (
        <>
          <Database className="w-4 h-4 text-amber-400 shrink-0" />
          <span>
            {pendientesCount} cobro(s) locales pendientes de sincronización.
          </span>
          {onReconectarYSubir && (
            <button
              onClick={onReconectarYSubir}
              className="px-3 py-1 rounded-xl bg-cyan-600 hover:bg-cyan-500 text-white text-[11px] font-bold transition"
            >
              Sincronizar Ahora
            </button>
          )}
        </>
      )}
    </div>
  );
};
