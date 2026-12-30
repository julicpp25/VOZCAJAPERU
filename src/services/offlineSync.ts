import { CobroRecord } from '../types/yape';

const SERVIDOR_URL =
  'https://script.google.com/macros/s/AKfycbw0_0UBYuP2yVjPHOmMDyLlehzvT41nuJPPCOnRw2Zd1V1Y57xI2nHUyVI1nSBhR7F_3w/exec';

export async function enviarCobroANube(
  cobro: CobroRecord,
  codigoTienda: string
): Promise<boolean> {
  try {
    const payload = {
      codigoTienda,
      nombre: `${cobro.nombre} (${cobro.metodo})`,
      monto: cobro.monto.toFixed(2),
      cajero: cobro.cajero,
      fecha: cobro.fecha,
      hora: cobro.hora,
      timestamp: cobro.timestamp,
    };

    await fetch(SERVIDOR_URL, {
      method: 'POST',
      mode: 'no-cors',
      headers: {
        'Content-Type': 'text/plain;charset=utf-8',
      },
      body: JSON.stringify(payload),
    });

    return true;
  } catch {
    return false;
  }
}

export function descargarHistorialCSV(
  cobros: CobroRecord[],
  tiendaId: string,
  nombreNegocio: string
): void {
  if (cobros.length === 0) return;

  const encabezados = [
    'ID Operacion',
    'Fecha',
    'Hora',
    'Negocio',
    'ID Tienda',
    'Cliente / Remitente',
    'Metodo de Pago',
    'Monto (S/)',
    'Cajero Responsable',
    'Estado Sincronizacion',
  ];

  const escaparCSV = (valor: string | number) => {
    const str = String(valor ?? '').replace(/"/g, '""');
    return `"${str}"`;
  };

  const filas = cobros.map((c) => [
    escaparCSV(c.id),
    escaparCSV(c.fecha),
    escaparCSV(c.hora),
    escaparCSV(nombreNegocio),
    escaparCSV(tiendaId),
    escaparCSV(c.nombre),
    escaparCSV(c.metodo),
    escaparCSV(c.monto.toFixed(2)),
    escaparCSV(c.cajero),
    escaparCSV(
      c.sincronizado === false
        ? 'Guardado Local SQLite (Pendiente de Nube)'
        : 'Sincronizado en Nube'
    ),
  ]);

  const totalGeneral = cobros.reduce((acc, item) => acc + item.monto, 0);
  const totalYape = cobros
    .filter((c) => c.metodo === 'Yape')
    .reduce((acc, item) => acc + item.monto, 0);
  const totalPlin = cobros
    .filter((c) => c.metodo === 'Plin')
    .reduce((acc, item) => acc + item.monto, 0);

  // Filas de resumen contable al final del CSV
  filas.push([]);
  filas.push([
    escaparCSV('RESUMEN CONTABLE'),
    escaparCSV(new Date().toLocaleDateString('es-PE')),
    escaparCSV(new Date().toTimeString().substring(0, 5)),
    escaparCSV(nombreNegocio),
    escaparCSV(tiendaId),
    escaparCSV(`Total Operaciones: ${cobros.length}`),
    escaparCSV(`Yape: S/ ${totalYape.toFixed(2)} | Plin: S/ ${totalPlin.toFixed(2)}`),
    escaparCSV(totalGeneral.toFixed(2)),
    escaparCSV('CIERRE DE SESION'),
    escaparCSV('VERIFICADO'),
  ]);

  // BOM UTF-8 (\uFEFF) para que Microsoft Excel en español abra tildes y símbolos correctamente
  const contenidoCSV =
    '\uFEFF' +
    [encabezados.map(escaparCSV).join(','), ...filas.map((f) => f.join(','))].join('\r\n');

  const blob = new Blob([contenidoCSV], { type: 'text/csv;charset=utf-8;' });
  const url = URL.createObjectURL(blob);
  const link = document.createElement('a');
  const fechaArchivo = new Date().toISOString().slice(0, 10);
  const tiendaLimpia = tiendaId.replace(/[^a-zA-Z0-9-_]/g, '_');

  link.href = url;
  link.setAttribute('download', `Reporte_Contable_YapeAlDia_${tiendaLimpia}_${fechaArchivo}.csv`);
  document.body.appendChild(link);
  link.click();
  document.body.removeChild(link);
  URL.revokeObjectURL(url);
}
