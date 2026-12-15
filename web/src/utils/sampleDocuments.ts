/**
 * Generates crisp canvas-rendered document images matching SampleDocumentGenerator.kt
 * so browser Tesseract.js OCR runs on real pixel images (never hardcoded fake outputs).
 */

export function renderSampleIncomeCertificateDataUrl(): string {
  const width = 1240;
  const height = 1754;
  const canvas = document.createElement('canvas');
  canvas.width = width;
  canvas.height = height;
  const ctx = canvas.getContext('2d');
  if (!ctx) return '';

  ctx.fillStyle = '#F9FAFB';
  ctx.fillRect(0, 0, width, height);

  ctx.strokeStyle = '#1E3A66';
  ctx.lineWidth = 4;
  ctx.strokeRect(44, 44, width - 88, height - 88);

  ctx.fillStyle = '#E6EEF8';
  ctx.fillRect(48, 48, width - 96, 202);

  ctx.textAlign = 'center';
  ctx.fillStyle = '#0D2447';
  ctx.font = 'bold 38px Georgia, serif';
  ctx.fillText('GOVERNMENT REVENUE DEPARTMENT', width / 2, 112);

  ctx.fillStyle = '#1E3A66';
  ctx.font = 'bold 27px Arial, sans-serif';
  ctx.fillText('APPLICATION FOR INCOME CERTIFICATE', width / 2, 164);

  ctx.fillStyle = '#475569';
  ctx.font = '22px Arial, sans-serif';
  ctx.fillText('MeeSeva / Tehsildar Office • Form IC-2026', width / 2, 212);

  // Photo box
  ctx.strokeStyle = '#64748B';
  ctx.lineWidth = 2.5;
  ctx.strokeRect(width - 260, 285, 180, 220);
  ctx.fillStyle = '#64748B';
  ctx.font = '20px Arial, sans-serif';
  ctx.fillText('Affix Passport', width - 170, 385);
  ctx.fillText('Photo Here', width - 170, 415);

  const rows: Array<[string, string]> = [
    ['Applicant Name:', 'Ramesh Kumar Goud'],
    ['Father / Husband Name:', 'Srinivas Rao'],
    ['Aadhaar Number:', '4829 1034 7712'],
    ['Ration Card No:', 'WAP1234567890'],
    ['Residential Address:', 'H.No 4-12, Gandhi Nagar, Suryapet Mandal'],
    ['Occupation:', 'Private Shop Assistant'],
    ['Annual Income:', ''],
    ['Purpose of Certificate:', 'College Scholarship & Fee Reimbursement'],
    ['Mandal Revenue Inspector Code:', 'MRI-SURYAPET-08'],
  ];

  ctx.textAlign = 'left';
  let y = 335;
  rows.forEach(([label, value], index) => {
    const maxRight = index < 2 ? width - 290 : width - 84;
    ctx.fillStyle = '#0F172A';
    ctx.font = value ? '27px Arial, sans-serif' : 'bold 27px Arial, sans-serif';
    ctx.fillText(`${label} ${value}`.trim(), 84, y);
    ctx.strokeStyle = '#94A3B8';
    ctx.lineWidth = 2;
    ctx.beginPath();
    ctx.moveTo(84, y + 18);
    ctx.lineTo(maxRight, y + 18);
    ctx.stroke();
    y += 116;
  });

  ctx.fillStyle = '#334155';
  ctx.font = 'italic 22px Arial, sans-serif';
  ctx.fillText(
    'Declaration: I hereby declare that the annual family income stated above is true.',
    84,
    1460
  );
  ctx.fillText('Enclosures: Aadhaar Card, Address Proof, Ration Card, Income Proof', 84, 1515);

  ctx.fillStyle = '#0F172A';
  ctx.font = 'bold 27px Arial, sans-serif';
  ctx.fillText('Signature of Applicant: ______________________', 84, 1625);

  return canvas.toDataURL('image/png');
}

export function renderSampleReceiptDataUrl(): string {
  const width = 1080;
  const height = 1440;
  const canvas = document.createElement('canvas');
  canvas.width = width;
  canvas.height = height;
  const ctx = canvas.getContext('2d');
  if (!ctx) return '';

  ctx.fillStyle = '#FCFCFA';
  ctx.fillRect(0, 0, width, height);

  ctx.textAlign = 'center';
  ctx.fillStyle = '#1E293B';
  ctx.font = 'bold 42px "Courier New", monospace';
  ctx.fillText('SRINIVASA SUPER MARKET', width / 2, 140);

  ctx.fillStyle = '#334155';
  ctx.font = '30px "Courier New", monospace';
  ctx.fillText('TAX INVOICE / CASH RECEIPT', width / 2, 200);

  ctx.textAlign = 'left';
  const lines = [
    'Bill No: INV-98421        Date: 15-12-2026',
    '------------------------------------------',
    '1. Sona Masoori Rice 10kg       Rs. 580.00',
    '2. Toor Dal 2kg                 Rs. 310.00',
    '3. Cooking Oil 1L               Rs. 155.00',
    '4. Fresh Milk 2L                Rs. 116.00',
    '------------------------------------------',
    'Subtotal:                       Rs. 1161.00',
    'CGST + SGST (5%):               Rs.   58.05',
    'Grand Total Paid (UPI):         Rs. 1219.05',
    '',
    'Thank you for shopping with us!',
  ];

  let y = 320;
  for (const line of lines) {
    ctx.fillText(line, 90, y);
    y += 72;
  }

  return canvas.toDataURL('image/png');
}
