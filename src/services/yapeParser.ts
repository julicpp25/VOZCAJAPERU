import { ParseResult } from '../types/yape';

export const FRASES_MOTIVADORAS = [
  "¡A seguir vendiendo!",
  "¡Excelente venta!",
  "¡Negocio en marcha!",
  "¡Sumando ganancias!",
  "¡Cliente satisfecho!",
  "¡El negocio crece!",
  "¡Buena racha!",
  "¡Caja llena!",
  "¡Éxito total!",
  "¡Seguimos facturando!",
  "¡Otro cliente feliz!",
  "¡Meta del día más cerca!",
  "¡Venta confirmada!",
  "¡Dinero en cuenta!",
  "¡Vamos por más!",
  "¡Caja activa!",
  "¡Produciendo al cien!",
  "¡Negocio imparable!",
  "¡Así da gusto vender!",
  "¡Cobro recibido!",
  "¡Directo a la ganancia!",
  "¡Suma y sigue!",
  "¡Día productivo!",
  "¡Gran trabajo en caja!",
  "¡Facturando con fuerza!",
  "¡Pago verificado!",
  "¡Negocio próspero!",
  "¡Récord de ventas!",
  "¡Sonríe, estamos vendiendo!",
  "¡Plata en mano!",
  "¡Ventas arriba!",
  "¡Día ganador!",
  "¡Así se hace!",
  "¡Caja sonriente!",
  "¡Comercio activo!",
  "¡Ganancia asegurada!",
  "¡Caja en positivo!",
  "¡Cero deudas, pura venta!",
  "¡Cosechando frutos!",
  "¡Venta limpia!",
  "¡Caja actualizada!"
];

// NIVEL 1: <= S/ 5.00 ("Modo Sencillo / Misión Pan" - 30 frases)
export const FRASES_BARRIO_SENCILLO = [
  "¡Todo suma, caserito, para el pan!",
  "¡Sol a sol se llena el chanchito!",
  "¡Ya salió para el pasaje!",
  "¡Sencillito pero seguro, causa!",
  "¡Gota a gota se llena la caja!",
  "¡Para el marciano de fruta!",
  "¡Ni el banco da tanto interés!",
  "¡Chiquito pero cumplidor!",
  "¡Ya salió para la cancha salada!",
  "¡De a pocos se llega lejos, sobrino!",
  "¡Para el chupete de fresa!",
  "¡Todo vale, nada se pierde!",
  "¡Caserito fiel nunca falla!",
  "¡Salió para el emoliente calientito!",
  "¡Más vale un sol seguro que cien volando!",
  "¡Para la galletita de media mañana!",
  "¡Empezamos calentando motores!",
  "¡Buena gente el casero, pagó al toque!",
  "¡Adiós fiado, hola efectivo!",
  "¡Para el pancito con torreja!",
  "¡Moneda a moneda crece la tienda!",
  "¡Sencillo bendecido, casero!",
  "¡Ya salió para la quinua con manzana!",
  "¡Poquito a poquito se arma el billetito!",
  "¡Para la gaseosita personal!",
  "¡Pagando al toque, así da gusto!",
  "¡Para el queque marmoleado!",
  "¡Un sol más para la alcancía!",
  "¡Chiquito pero poderoso!",
  "¡Con fe, que hoy reventamos la caja!"
];

// NIVEL 2: S/ 5.01 a S/ 30.00 ("Modo Caserito Fino / Menú" - 30 frases)
export const FRASES_BARRIO_MEDIANO = [
  "¡Habla bien, ya salió para el menú ejecutivo!",
  "¡Caserito fino, regresa pronto!",
  "¡Con su yapecito da gusto atender!",
  "¡Ya salió para el chaufa con wantán!",
  "¡Esa gente cumplidora vale oro!",
  "¡Suave con el billete que quema!",
  "¡Así da gusto abrir temprano!",
  "¡Para el lomo saltado bien jugoso!",
  "¡Buena voz, cliente estrella!",
  "¡Sin regatear, como buen casero!",
  "¡Ya salió para la chicha morada de litro!",
  "¡Plata fresca para el negocio!",
  "¡Ese pago sonó a música para mis oídos!",
  "¡Qué elegancia de cliente!",
  "¡Directo al bolsillo, sin escalas!",
  "¡Ya salió para el tallarín saltado!",
  "¡Caserito de campeonato!",
  "¡Hoy no se fía, hoy se factura!",
  "¡Rico pago, bien despachado!",
  "¡Para el caldito de gallina con presa grande!",
  "¡Ese casero sí sabe comprar!",
  "¡Pagando y andando, qué maravilla!",
  "¡Se mueve la mercadería, causa!",
  "¡Salió para el sanguche de chicharrón!",
  "¡Qué bonito suena cuando entra plata!",
  "¡Atención cinco estrellas para el casero!",
  "¡Caja contenta, dueño feliz!",
  "¡Para la salchipapa bien taipá!",
  "¡Venta redondita, sin vueltas!",
  "¡Sigue así que hoy rompemos récord!"
];

// NIVEL 3: S/ 30.01 a S/ 99.99 ("Modo Pollito a la Brasa / VIP" - 30 frases)
export const FRASES_BARRIO_POLLO = [
  "¡Uy curuju, hoy comemos pollito a la brasa con papas!",
  "¡Ese casero sí sabe comprar, caramba!",
  "¡Cierra la calle que llegó el patrón!",
  "¡Saca la vuelta a la crisis, estamos facturando!",
  "¡Hoy sale su ceviche mixto con chicharrón!",
  "¡Qué elegancia la de Francia!",
  "¡Asu mare, se lució el casero!",
  "¡Pásame la crema huancaína que hoy se festeja!",
  "¡Con este cobro nos vamos para arriba!",
  "¡Eso sí es comprar con categoría!",
  "¡Billetón al bolsillo, negocio bendecido!",
  "¡Pónganle alfombra roja a este cliente!",
  "¡Hoy sale su parrilla familiar!",
  "¡Qué tal compraza, casero de lujo!",
  "¡La competencia está llorando, nosotros cobrando!",
  "¡Suave que la caja está echando humo!",
  "¡Para el arroz con mariscos bien servido!",
  "¡Cliente fino no pide rebaja, paga al toque!",
  "¡Así cualquiera trabaja con alegría!",
  "¡Se activó la racha ganadora del barrio!",
  "¡Hoy cenamos como reyes, familia!",
  "¡Ese sonido huele a progreso!",
  "¡Fuerte y claro, como nos gusta!",
  "¡Para el anticucho con pancita y choclo!",
  "¡Tremendo movimiento en el mostrador!",
  "¡Ponle su yapita que el cliente se portó bien!",
  "¡Estamos en modo imparable, causa!",
  "¡Directo para reponer mercadería de primera!",
  "¡Eso se llama comprar sin miedo al éxito!",
  "¡Un aplauso para el casero que pagó al contado!"
];

// NIVEL 4: >= S/ 100.00 ("Modo Patrón / Tío Rico" - 30 frases)
export const FRASES_BARRIO_PATRON = [
  "¡Asu mare, llegó el tío rico del barrio!",
  "¡Alerta de tiburón, cierra la puerta con candado!",
  "¡Tráiganle una silla VIP y su gaseosa helada a este casero!",
  "¡Hoy se arma la jarana, tremendo billetón!",
  "¡Con razón tembló el celular, qué tal cobro!",
  "¡Nivel Dios desbloqueado en la caja!",
  "¡Guarda ese billete bajo siete llaves!",
  "¡Ese cliente merece estatua en la entrada!",
  "¡Qué tal golazo de media cancha!",
  "¡Llegó el verdadero patrón del maletín!",
  "¡Con esta venta ya salvamos el día entero!",
  "¡Suenen las trompetas que entró plata fuerte!",
  "¡Asu qué abuso, ese casero está forrado!",
  "¡Hoy nadie duerme, estamos millonarios!",
  "¡Llama al blindado que la caja rebalsó!",
  "¡Puro peso pesado compra en esta tienda!",
  "¡Sin palabras, me quito el sombrero ante el cliente!",
  "¡Hoy sale su caja china para todo el equipo!",
  "¡Qué abuso, rompimos el techo de ventas!",
  "¡Atiéndelo como rey que acaba de coronar la caja!",
  "¡Eso no es un pago, es una bendición!",
  "¡Agárrate fuerte que despegó el negocio!",
  "¡Póngale música criolla que llegó el inversionista!",
  "¡Venta histórica en el mostrador!",
  "¡Con clientes así nos abrimos otra sucursal!",
  "¡Brilla la pantalla con tremendo monto!",
  "¡Fuego en la caja, entró billete grande!",
  "¡Ese casero juega en las grandes ligas!",
  "¡Aplausos de pie para el campeón del día!",
  "¡Coronamos la jornada por todo lo alto!"
];

export type ModoFraseVoz = 'MOTIVADOR' | 'BARRIO';

export function obtenerModoFraseActivo(): ModoFraseVoz {
  try {
    const guardado = localStorage.getItem('yapealdia_modo_frases_voz');
    return guardado === 'BARRIO' ? 'BARRIO' : 'MOTIVADOR';
  } catch {
    return 'MOTIVADOR';
  }
}

export function guardarModoFraseActivo(modo: ModoFraseVoz) {
  try {
    localStorage.setItem('yapealdia_modo_frases_voz', modo);
  } catch {}
}

export function obtenerFrasePorModoYMonto(monto: number, modo?: ModoFraseVoz): string {
  const modoActual = modo ?? obtenerModoFraseActivo();
  if (modoActual !== 'BARRIO') {
    return FRASES_MOTIVADORAS[Math.floor(Math.random() * FRASES_MOTIVADORAS.length)];
  }
  if (monto <= 5.0) {
    return FRASES_BARRIO_SENCILLO[Math.floor(Math.random() * FRASES_BARRIO_SENCILLO.length)];
  }
  if (monto <= 30.0) {
    return FRASES_BARRIO_MEDIANO[Math.floor(Math.random() * FRASES_BARRIO_MEDIANO.length)];
  }
  if (monto < 100.0) {
    return FRASES_BARRIO_POLLO[Math.floor(Math.random() * FRASES_BARRIO_POLLO.length)];
  }
  return FRASES_BARRIO_PATRON[Math.floor(Math.random() * FRASES_BARRIO_PATRON.length)];
}

export function extraerMontoSeguroEnSoles(texto: string): number {
  const match = texto.match(/(?:S\/\.?|PEN)\s*([0-9]{1,3}(?:[.,][0-9]{3})+(?:[.,][0-9]{1,2})?|[0-9]+(?:[.,][0-9]{1,2})?)/i);
  if (!match) return 0;
  let crudo = match[1].trim();
  if (crudo.includes(',') && crudo.includes('.')) {
    const ultimaComa = crudo.lastIndexOf(',');
    const ultimoPunto = crudo.lastIndexOf('.');
    crudo = ultimaComa > ultimoPunto
      ? crudo.replace(/\./g, '').replace(',', '.')
      : crudo.replace(/,/g, '');
  } else if (crudo.includes(',')) {
    const partes = crudo.split(',');
    const despuesComa = partes[partes.length - 1] || '';
    crudo = despuesComa.length === 3 && partes.length >= 2
      ? crudo.replace(/,/g, '')
      : crudo.replace(',', '.');
  }
  const num = parseFloat(crudo);
  return isNaN(num) ? 0 : num;
}

export function parseNotificacion(texto: string, pkgName?: string, modoFrase?: ModoFraseVoz): ParseResult {
  const t = texto.trim();

  // 1. Escudo Publicidad
  const esPublicidad = /(crédito|credito|préstamo|prestamo|pre-aprobado|aprobado al instante|pide tu|promoción|promo|descuento|sorteo|gana|premios|seguro|paga tus servicios|solicita)/i.test(t);
  if (esPublicidad) {
    return {
      esValido: false,
      esPublicidad: true,
      metodo: 'Desconocido',
      monto: 0,
      remitente: '',
      fraseVoz: '',
      razonDescarte: 'Descartado por Escudo 1: Es una notificación de publicidad, préstamos o servicios del banco, no un pago de cliente.',
    };
  }

  // 2. Escudo Verbo de Pago Obligatorio (Ampliado con Protección #6)
  const tieneVerboPago =
    /(te ha plinead|te ha pinead|ha plinead|ha pinead|plinead[oa]|pinead[oa]|te pline|pline[oó]|plineo|te ha yapead|ha yapead|yapead[oa]|te yape|yape[oó]|yapeo|te ha enviad|ha enviad|te envi|te ha mandad|te mand|te ha transferid|transfiri|recibiste un pago|pago de|recibiste un yape|recibiste un plin|has recibido un plin|has recibido un yape|envi[oó] un plin|envi[oó] por plin|transferencia plin|operaci[oó]n plin|abono plin|te hicieron un plin|te hicieron un yape|confirmaci[oó]n de pago|recibiste)/i.test(
      t
    );
  if (!tieneVerboPago) {
    return {
      esValido: false,
      esPublicidad: false,
      metodo: 'Desconocido',
      monto: 0,
      remitente: '',
      fraseVoz: '',
      razonDescarte: 'Descartado por Escudo 2: No contiene ningún verbo de pago válido (ej: "te envió", "te ha plineado", "te yapeó").',
    };
  }

  // 3. Extraer Monto en Soles con soporte seguro de separador de miles (Protección #1)
  const montoNum = extraerMontoSeguroEnSoles(t);
  if (montoNum <= 0) {
    return {
      esValido: false,
      esPublicidad: false,
      metodo: 'Desconocido',
      monto: 0,
      remitente: '',
      fraseVoz: '',
      razonDescarte: 'Descartado por Escudo 3: No se pudo identificar un monto válido en Soles (S/ o PEN).',
    };
  }

  // Detectar Método
  let metodo = 'Yape';
  if (
    /plin|pinead|interbank|bbva|scotiabank|banbif/i.test(t) ||
    (pkgName && /interbank|bbva|scotiabank|banbif|plin/i.test(pkgName))
  ) {
    metodo = 'Plin';
  } else if (/transferencia/i.test(t)) {
    metodo = 'Transferencia';
  }

  // 4. Extraer Remitente Limpio
  let remitente = 'Cliente';
  const regexVerbos =
    /(te ha plinead[oa]|te ha pinead[oa]|ha plinead[oa]|ha pinead[oa]|te pline[oó]|plinead[oa]|pinead[oa]|pline[oó]|te ha yapead[oa]|ha yapead[oa]|te yape[oó]|yapead[oa]|yape[oó]|te ha enviad[oa]|ha enviad[oa]|te envi[oó]|te ha transferid[oa]|transfiri[oó]|te ha mandad[oa]|te mand[oó]|te hicieron un plin|te hicieron un yape|recibiste un pago de|recibiste un plin de|recibiste un yape de|has recibido un plin de|pago de)/i;

  if (regexVerbos.test(t)) {
    const antes = t.split(regexVerbos)[0];
    const limpia = antes
      .replace(
        /(¡|!|Confirmación de Pago\.?|Confirmacion de Pago\.?|Te llegó un Yape|Recibiste un Plin|Yape\.?|Plin\.?|Interbank\.?|BBVA\.?|Scotiabank\.?|BanBif\.?|Pago\.?|Notificación\.?|:|-)/gi,
        ''
      )
      .trim();
    if (limpia.length >= 3) {
      remitente = limpia;
    }
  }

  // Si el nombre aparece después ("de Juan Pérez")
  if (remitente === 'Cliente' || remitente.length < 3) {
    const matchDe = t.match(/(?:de|por)\s+([A-Za-zÀ-ÿ\s]{3,35})/i);
    if (matchDe && matchDe[1]) {
      const candidata = matchDe[1].trim();
      if (!/yape|plin/i.test(candidata)) {
        remitente = candidata;
      }
    }
  }

  const animo = obtenerFrasePorModoYMonto(montoNum, modoFrase);
  const fraseMonto = montoNum === 1 ? 'un sol' : `${montoNum.toFixed(2)} soles`;
  const fraseVoz = `¡Te llegó un ${metodo} de ${fraseMonto}! ${animo}`;

  return {
    esValido: true,
    esPublicidad: false,
    metodo,
    monto: montoNum,
    remitente,
    fraseVoz,
  };
}

export function hablarTexto(texto: string, onEnd?: () => void) {
  if (typeof window === 'undefined' || !window.speechSynthesis) return;

  window.speechSynthesis.cancel();
  const utterance = new SpeechSynthesisUtterance(texto);
  utterance.lang = 'es-PE';
  utterance.rate = 1.05;
  utterance.pitch = 1.04;

  const voices = window.speechSynthesis.getVoices();
  const esVoice = voices.find(
    (v) => v.lang.startsWith('es-PE') || v.lang.startsWith('es-419') || v.lang.startsWith('es-')
  );
  if (esVoice) utterance.voice = esVoice;

  if (onEnd) {
    utterance.onend = onEnd;
  }

  window.speechSynthesis.speak(utterance);
}
