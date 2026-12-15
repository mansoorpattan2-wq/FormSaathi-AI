import React, { useEffect, useMemo, useRef, useState } from 'react';
import {
  AlertTriangle,
  ArrowLeft,
  ArrowRight,
  BookOpen,
  CheckCircle2,
  ClipboardCheck,
  Copy,
  FileCheck2,
  FileSearch,
  FileWarning,
  Globe,
  HelpCircle,
  Home,
  Lock,
  ScanLine,
  ShieldCheck,
  Sparkles,
  Square,
  Upload,
  Volume2,
  X,
} from 'lucide-react';
import { createWorker } from 'tesseract.js';
import rawKnowledgeBase from './data/knowledge_base.json';
import { UI_STRINGS } from './i18n/uiStrings';
import type {
  AppLanguage,
  DetectedField,
  DocumentAvailability,
  KnowledgeBase,
  OcrOutcome,
  ScanSourceType,
  ScreenId,
  UnknownField,
} from './types';
import { evaluateDocuments, generateReadinessReport } from './utils/documentValidator';
import { createManualFields, isFieldFilled, parseOcrDocument } from './utils/formParser';
import {
  renderSampleIncomeCertificateDataUrl,
  renderSampleReceiptDataUrl,
} from './utils/sampleDocuments';
import { isSpeechSupported, speakText, stopSpeaking } from './utils/voiceAssistant';

const KB = rawKnowledgeBase as KnowledgeBase;
const STORAGE_KEY = 'formsaathi_web_state_v1';

type SavedState = {
  language?: AppLanguage;
  authorityId?: string;
  speechRate?: number;
  fieldValues?: Record<string, string>;
  availabilityMap?: Record<string, DocumentAvailability>;
};

function loadSavedState(): SavedState {
  try {
    const raw = localStorage.getItem(STORAGE_KEY);
    return raw ? (JSON.parse(raw) as SavedState) : {};
  } catch {
    return {};
  }
}

export default function App() {
  const saved = useMemo(() => loadSavedState(), []);
  const incomeTemplate = useMemo(
    () => KB.forms.find((f) => f.id === 'income_certificate') ?? KB.forms[0],
    []
  );

  const [language, setLanguage] = useState<AppLanguage>(saved.language ?? 'en');
  const [screen, setScreen] = useState<ScreenId>('home');
  const [authorityId, setAuthorityId] = useState<string>(
    saved.authorityId ?? KB.authorityProfiles[0].id
  );
  const [speechRate, setSpeechRate] = useState<number>(saved.speechRate ?? 1.0);
  const [isSpeaking, setIsSpeaking] = useState(false);

  const [fields, setFields] = useState<DetectedField[]>(() => {
    const base = createManualFields(incomeTemplate);
    if (!saved.fieldValues) return base;
    return base.map((f) => ({
      ...f,
      userValue: saved.fieldValues?.[f.definition.id] ?? f.userValue,
    }));
  });

  const [availabilityMap, setAvailabilityMap] = useState<Record<string, DocumentAvailability>>(
    saved.availabilityMap ?? {}
  );

  const [unknownFields, setUnknownFields] = useState<UnknownField[]>([]);
  const [ocrOutcome, setOcrOutcome] = useState<OcrOutcome | null>(null);
  const [previewImageUrl, setPreviewImageUrl] = useState<string | null>(null);
  const [ocrLoading, setOcrLoading] = useState<{ active: boolean; progress: number; label: string }>({
    active: false,
    progress: 0,
    label: '',
  });
  const [pastedText, setPastedText] = useState('');
  const [guideIndex, setGuideIndex] = useState(0);
  const [copiedSummary, setCopiedSummary] = useState(false);

  const fileInputRef = useRef<HTMLInputElement | null>(null);
  const t = UI_STRINGS[language];

  useEffect(() => {
    try {
      const fieldValues: Record<string, string> = {};
      fields.forEach((f) => {
        if (f.userValue) fieldValues[f.definition.id] = f.userValue;
      });
      localStorage.setItem(
        STORAGE_KEY,
        JSON.stringify({
          language,
          authorityId,
          speechRate,
          fieldValues,
          availabilityMap,
        } satisfies SavedState)
      );
    } catch {
      // Ignore storage quota errors
    }
  }, [language, authorityId, speechRate, fields, availabilityMap]);

  useEffect(() => {
    return () => stopSpeaking();
  }, []);

  const evaluatedDocs = useMemo(
    () => evaluateDocuments(incomeTemplate, fields, availabilityMap, authorityId),
    [incomeTemplate, fields, availabilityMap, authorityId]
  );

  const readinessReport = useMemo(
    () => generateReadinessReport(language, fields, evaluatedDocs, unknownFields.length),
    [language, fields, evaluatedDocs, unknownFields.length]
  );

  const selectedAuthority = useMemo(
    () => KB.authorityProfiles.find((a) => a.id === authorityId) ?? KB.authorityProfiles[0],
    [authorityId]
  );

  function updateFieldValue(fieldId: string, value: string) {
    setFields((prev) =>
      prev.map((f) => (f.definition.id === fieldId ? { ...f, userValue: value } : f))
    );
  }

  function applyOutcome(outcome: OcrOutcome) {
    setOcrOutcome(outcome);
    if (outcome.kind === 'supported') {
      setFields(outcome.detectedFields);
      setUnknownFields(outcome.unknownFields);
      setGuideIndex(0);
    }
    setScreen('review');
  }

  async function runImageOcr(imageSrc: string, sourceType: ScanSourceType) {
    setPreviewImageUrl(imageSrc);
    setOcrLoading({ active: true, progress: 5, label: t.ocrRunning });

    try {
      const worker = await createWorker('eng', 1, {
        logger: (m) => {
          if (m.status === 'recognizing text' && typeof m.progress === 'number') {
            setOcrLoading({
              active: true,
              progress: Math.max(15, Math.round(m.progress * 100)),
              label: t.ocrRunning,
            });
          }
        },
      });
      const result = await worker.recognize(imageSrc);
      await worker.terminate();

      const rawText = result.data.text ?? '';
      const rawLines = rawText
        .split(/\r?\n/)
        .map((line) => line.trim())
        .filter(Boolean)
        .map((line) => ({
          text: line,
          confidence:
            typeof result.data.confidence === 'number'
              ? result.data.confidence / 100
              : undefined,
        }));

      const outcome = parseOcrDocument(
        rawText,
        rawLines,
        KB,
        sourceType,
        typeof result.data.confidence === 'number' ? result.data.confidence / 100 : undefined
      );
      setOcrLoading({ active: false, progress: 100, label: '' });
      applyOutcome(outcome);
    } catch (err) {
      setOcrLoading({ active: false, progress: 0, label: '' });
      setOcrOutcome({
        kind: 'error',
        isEmptyText: false,
        message:
          err instanceof Error
            ? `OCR failed in browser: ${err.message}`
            : 'Unable to run browser OCR on this image.',
      });
      setScreen('review');
    }
  }

  function handleSampleScan(kind: 'income' | 'receipt') {
    if (kind === 'income') {
      const dataUrl = renderSampleIncomeCertificateDataUrl();
      setScreen('scanner');
      void runImageOcr(dataUrl, 'sample_income');
    } else {
      const dataUrl = renderSampleReceiptDataUrl();
      setScreen('scanner');
      void runImageOcr(dataUrl, 'sample_receipt');
    }
  }

  function handleFileChange(e: React.ChangeEvent<HTMLInputElement>) {
    const file = e.target.files?.[0];
    if (!file) return;
    const reader = new FileReader();
    reader.onload = () => {
      if (typeof reader.result === 'string') {
        void runImageOcr(reader.result, 'upload');
      }
    };
    reader.readAsDataURL(file);
    e.target.value = '';
  }

  function handleParsePastedText() {
    setPreviewImageUrl(null);
    const lines = pastedText
      .split(/\r?\n/)
      .map((l) => l.trim())
      .filter(Boolean)
      .map((text) => ({ text, confidence: 1 }));
    const outcome = parseOcrDocument(pastedText, lines, KB, 'text', 1);
    applyOutcome(outcome);
  }

  function handleOpenManual() {
    setOcrOutcome({
      kind: 'supported',
      formTemplate: incomeTemplate,
      rawText: '',
      matchedKeywordsCount: 0,
      detectedFields: fields,
      unknownFields: [],
      sourceType: 'manual',
    });
    setGuideIndex(0);
    setScreen('guide');
  }

  function handleSpeak(textToSpeak: string) {
    if (isSpeaking) {
      stopSpeaking();
      setIsSpeaking(false);
      return;
    }
    speakText(
      textToSpeak,
      language,
      speechRate,
      () => setIsSpeaking(true),
      () => setIsSpeaking(false),
      () => setIsSpeaking(false)
    );
  }

  function handleCopySummary() {
    const lines = [
      `FormSaathi Readiness Report — ${incomeTemplate.title[language]}`,
      `Authority: ${selectedAuthority.name[language]}`,
      `Score: ${readinessReport.readinessPercent}% (${readinessReport.status})`,
      `Fields Filled: ${readinessReport.filledRequiredFields}/${readinessReport.totalRequiredFields}`,
      `Mandatory Docs Ready: ${readinessReport.availableMandatoryDocs}/${readinessReport.totalMandatoryDocs}`,
      '',
      'Next Steps:',
      ...readinessReport.actionSteps.map((step, i) => `${i + 1}. ${step}`),
    ];
    void navigator.clipboard?.writeText(lines.join('\n')).then(() => {
      setCopiedSummary(true);
      setTimeout(() => setCopiedSummary(false), 2500);
    });
  }

  const navItems: Array<{ id: ScreenId; label: string; icon: React.ReactNode }> = [
    { id: 'home', label: t.navHome, icon: <Home size={15} /> },
    { id: 'scanner', label: t.navScanner, icon: <ScanLine size={15} /> },
    { id: 'review', label: t.navReview, icon: <FileSearch size={15} /> },
    { id: 'guide', label: t.navGuide, icon: <BookOpen size={15} /> },
    { id: 'checklist', label: t.navChecklist, icon: <ClipboardCheck size={15} /> },
    { id: 'readiness', label: t.navReadiness, icon: <FileCheck2 size={15} /> },
  ];

  const activeField = fields[guideIndex] ?? fields[0];

  return (
    <div className="app-shell">
      <header className="topbar">
        <div className="topbar-inner">
          <div
            className="brand-group"
            onClick={() => {
              stopSpeaking();
              setIsSpeaking(false);
              setScreen('home');
            }}
          >
            <div className="brand-icon">FS</div>
            <div>
              <div className="brand-title">{t.appName}</div>
              <div className="brand-sub">{t.tagline}</div>
            </div>
          </div>

          <div className="topbar-controls">
            <span className="privacy-pill">
              <Lock size={13} />
              {t.privacyBadge}
            </span>
            <div className="lang-switcher" role="group" aria-label="Language">
              {(
                [
                  ['en', 'EN'],
                  ['te', 'తెలుగు'],
                  ['hi', 'हिन्दी'],
                ] as const
              ).map(([code, label]) => (
                <button
                  key={code}
                  type="button"
                  className={`lang-btn ${language === code ? 'active' : ''}`}
                  onClick={() => {
                    stopSpeaking();
                    setIsSpeaking(false);
                    setLanguage(code);
                  }}
                >
                  {label}
                </button>
              ))}
            </div>
          </div>
        </div>
      </header>

      <nav className="stepbar" aria-label="Workflow steps">
        <div className="stepbar-inner">
          {navItems.map((item, idx) => (
            <button
              key={item.id}
              type="button"
              className={`step-pill ${screen === item.id ? 'active' : ''}`}
              onClick={() => {
                stopSpeaking();
                setIsSpeaking(false);
                setScreen(item.id);
              }}
            >
              <span className="step-num">{idx + 1}</span>
              {item.icon}
              <span>{item.label}</span>
            </button>
          ))}
        </div>
      </nav>

      <main className="main">
        {screen === 'home' && (
          <div style={{ display: 'grid', gap: 22 }}>
            <section className="hero-card">
              <h1>{t.heroTitle}</h1>
              <p>{t.heroSubtitle}</p>
              <div className="btn-row">
                <button
                  type="button"
                  className="btn btn-teal"
                  onClick={() => setScreen('scanner')}
                >
                  <ScanLine size={18} />
                  {t.scanFormCta}
                </button>
                <button
                  type="button"
                  className="btn btn-light"
                  onClick={() => handleSampleScan('income')}
                >
                  <Sparkles size={18} />
                  {t.sampleIncomeCta}
                </button>
                <button
                  type="button"
                  className="btn btn-light"
                  onClick={() => handleSampleScan('receipt')}
                >
                  <AlertTriangle size={18} />
                  {t.sampleReceiptCta}
                </button>
                <button
                  type="button"
                  className="btn btn-light"
                  onClick={handleOpenManual}
                >
                  <BookOpen size={18} />
                  {t.manualFillCta}
                </button>
              </div>
            </section>

            <section>
              <h2 style={{ fontSize: '1.2rem', marginBottom: 14 }}>{t.supportedFormsTitle}</h2>
              <div className="grid-3">
                {KB.forms.map((form) => (
                  <div
                    key={form.id}
                    className="card"
                    style={{
                      display: 'flex',
                      flexDirection: 'column',
                      justifyContent: 'space-between',
                      gap: 14,
                    }}
                  >
                    <div>
                      <div
                        style={{
                          display: 'flex',
                          justifyContent: 'space-between',
                          alignItems: 'center',
                          gap: 8,
                          marginBottom: 10,
                        }}
                      >
                        <span
                          className={`badge ${form.supported ? 'badge-emerald' : 'badge-amber'}`}
                        >
                          {form.supported ? t.supportedBadge : t.comingSoonBadge}
                        </span>
                      </div>
                      <h3 style={{ fontSize: '1.05rem', marginBottom: 6 }}>
                        {form.title[language]}
                      </h3>
                      <div
                        style={{
                          fontSize: '0.8rem',
                          color: 'var(--teal-dark)',
                          fontWeight: 600,
                          marginBottom: 8,
                        }}
                      >
                        {form.department[language]}
                      </div>
                      <p
                        style={{
                          margin: 0,
                          fontSize: '0.88rem',
                          color: 'var(--ink-secondary)',
                          lineHeight: 1.5,
                        }}
                      >
                        {form.description[language]}
                      </p>
                    </div>
                    {form.supported && (
                      <div className="btn-row">
                        <button
                          type="button"
                          className="btn btn-navy"
                          style={{ width: '100%' }}
                          onClick={handleOpenManual}
                        >
                          {t.manualFillCta}
                          <ArrowRight size={16} />
                        </button>
                      </div>
                    )}
                  </div>
                ))}
              </div>
            </section>

            <section className="card" style={{ background: '#F0FDFA', borderColor: '#99F6E4' }}>
              <div style={{ display: 'flex', gap: 14, alignItems: 'flex-start' }}>
                <ShieldCheck size={24} color="#0F766E" style={{ flexShrink: 0, marginTop: 2 }} />
                <div>
                  <h3 style={{ fontSize: '1rem', marginBottom: 6, color: '#064E47' }}>
                    {t.privacyCardTitle}
                  </h3>
                  <p
                    style={{
                      margin: '0 0 10px',
                      fontSize: '0.9rem',
                      color: '#115E59',
                      lineHeight: 1.55,
                    }}
                  >
                    {t.privacyCardDesc}
                  </p>
                  <a
                    href="https://github.com/mansoorpattan2-wq/FormSaathi-AI"
                    target="_blank"
                    rel="noreferrer"
                    style={{
                      color: '#0D2447',
                      fontWeight: 700,
                      fontSize: '0.88rem',
                      textDecoration: 'underline',
                    }}
                  >
                    {t.androidRepoLabel} ↗
                  </a>
                </div>
              </div>
            </section>
          </div>
        )}

        {screen === 'scanner' && (
          <div style={{ display: 'grid', gap: 20 }}>
            <div>
              <h1 style={{ fontSize: '1.5rem', marginBottom: 6 }}>{t.scannerTitle}</h1>
              <p style={{ margin: 0, color: 'var(--ink-secondary)' }}>{t.scannerSubtitle}</p>
            </div>

            {ocrLoading.active && (
              <div className="card" style={{ borderColor: 'var(--teal-accent)' }}>
                <div
                  style={{
                    display: 'flex',
                    justifyContent: 'space-between',
                    marginBottom: 8,
                    fontWeight: 600,
                  }}
                >
                  <span>{ocrLoading.label}...</span>
                  <span>{ocrLoading.progress}%</span>
                </div>
                <div className="progress-track">
                  <div className="progress-fill" style={{ width: `${ocrLoading.progress}%` }} />
                </div>
              </div>
            )}

            <div className="grid-2">
              <div className="card" style={{ display: 'grid', gap: 14 }}>
                <h2 style={{ fontSize: '1.1rem' }}>{t.uploadPhotoTitle}</h2>
                <p style={{ margin: 0, fontSize: '0.9rem', color: 'var(--ink-secondary)' }}>
                  {t.uploadPhotoDesc}
                </p>
                <input
                  ref={fileInputRef}
                  type="file"
                  accept="image/*"
                  capture="environment"
                  style={{ display: 'none' }}
                  onChange={handleFileChange}
                />
                <button
                  type="button"
                  className="btn btn-teal"
                  disabled={ocrLoading.active}
                  onClick={() => fileInputRef.current?.click()}
                >
                  <Upload size={18} />
                  {t.chooseImageBtn}
                </button>

                {previewImageUrl && (
                  <img
                    src={previewImageUrl}
                    alt="Scanned form preview"
                    className="sample-preview"
                  />
                )}
              </div>

              <div className="card" style={{ display: 'grid', gap: 14 }}>
                <h2 style={{ fontSize: '1.1rem' }}>{t.builtInSamplesTitle}</h2>

                <div
                  style={{
                    padding: 14,
                    borderRadius: 12,
                    border: '1px solid var(--border)',
                    background: 'var(--bg)',
                  }}
                >
                  <h3 style={{ fontSize: '0.98rem', marginBottom: 4 }}>{t.sampleIncomeTitle}</h3>
                  <p
                    style={{
                      margin: '0 0 12px',
                      fontSize: '0.85rem',
                      color: 'var(--ink-secondary)',
                    }}
                  >
                    {t.sampleIncomeDesc}
                  </p>
                  <button
                    type="button"
                    className="btn btn-navy"
                    disabled={ocrLoading.active}
                    onClick={() => handleSampleScan('income')}
                  >
                    <Sparkles size={16} />
                    {t.sampleIncomeCta}
                  </button>
                </div>

                <div
                  style={{
                    padding: 14,
                    borderRadius: 12,
                    border: '1px solid var(--border)',
                    background: 'var(--bg)',
                  }}
                >
                  <h3 style={{ fontSize: '0.98rem', marginBottom: 4 }}>{t.sampleReceiptTitle}</h3>
                  <p
                    style={{
                      margin: '0 0 12px',
                      fontSize: '0.85rem',
                      color: 'var(--ink-secondary)',
                    }}
                  >
                    {t.sampleReceiptDesc}
                  </p>
                  <button
                    type="button"
                    className="btn btn-outline"
                    disabled={ocrLoading.active}
                    onClick={() => handleSampleScan('receipt')}
                  >
                    <FileWarning size={16} />
                    {t.sampleReceiptCta}
                  </button>
                </div>
              </div>
            </div>

            <div className="card" style={{ display: 'grid', gap: 12 }}>
              <h2 style={{ fontSize: '1.05rem' }}>{t.pasteTextTitle}</h2>
              <textarea
                rows={4}
                className="field-textarea"
                value={pastedText}
                onChange={(e) => setPastedText(e.target.value)}
                placeholder={t.pasteTextPlaceholder}
              />
              <div>
                <button
                  type="button"
                  className="btn btn-outline"
                  disabled={!pastedText.trim() || ocrLoading.active}
                  onClick={handleParsePastedText}
                >
                  <FileSearch size={16} />
                  {t.parseTextBtn}
                </button>
              </div>
            </div>
          </div>
        )}

        {screen === 'review' && (
          <div style={{ display: 'grid', gap: 18 }}>
            <div
              style={{
                display: 'flex',
                justifyContent: 'space-between',
                alignItems: 'center',
                flexWrap: 'wrap',
                gap: 12,
              }}
            >
              <h1 style={{ fontSize: '1.45rem' }}>{t.reviewTitle}</h1>
              <button
                type="button"
                className="btn btn-outline"
                onClick={() => setScreen('scanner')}
              >
                <ArrowLeft size={16} />
                {t.scanAnotherBtn}
              </button>
            </div>

            {ocrOutcome?.kind === 'unsupported' && (
              <div className="card" style={{ display: 'grid', gap: 16, borderColor: '#FCD34D' }}>
                <div className="alert alert-amber">
                  <AlertTriangle size={22} style={{ flexShrink: 0 }} />
                  <div>
                    <h2 style={{ fontSize: '1.1rem', marginBottom: 4 }}>{t.unsupportedTitle}</h2>
                    <p style={{ margin: 0, fontSize: '0.92rem' }}>{t.unsupportedDesc}</p>
                  </div>
                </div>

                <div>
                  <div style={{ fontSize: '0.82rem', fontWeight: 700, color: 'var(--ink-secondary)' }}>
                    {t.detectedHeaderLabel}
                  </div>
                  <div style={{ fontWeight: 700, fontSize: '1.05rem', marginTop: 4 }}>
                    {ocrOutcome.detectedHeadline}
                  </div>
                  <div style={{ fontSize: '0.86rem', color: 'var(--ink-secondary)', marginTop: 4 }}>
                    {ocrOutcome.reason}
                  </div>
                </div>

                <div>
                  <div
                    style={{
                      fontSize: '0.82rem',
                      fontWeight: 700,
                      color: 'var(--ink-secondary)',
                      marginBottom: 6,
                    }}
                  >
                    {t.rawOcrTextLabel}
                  </div>
                  <pre
                    style={{
                      margin: 0,
                      padding: 14,
                      borderRadius: 10,
                      background: 'var(--muted)',
                      fontSize: '0.82rem',
                      overflowX: 'auto',
                      whiteSpace: 'pre-wrap',
                    }}
                  >
                    {ocrOutcome.rawText}
                  </pre>
                </div>

                <div className="btn-row">
                  <button
                    type="button"
                    className="btn btn-navy"
                    onClick={() => setScreen('scanner')}
                  >
                    {t.scanAnotherBtn}
                  </button>
                  <button type="button" className="btn btn-teal" onClick={handleOpenManual}>
                    {t.openManualGuideBtn}
                  </button>
                </div>
              </div>
            )}

            {ocrOutcome?.kind === 'error' && (
              <div className="alert alert-crimson">
                <AlertTriangle size={22} />
                <div>
                  <strong>OCR Error:</strong> {ocrOutcome.message}
                </div>
              </div>
            )}

            {ocrOutcome?.kind !== 'unsupported' && ocrOutcome?.kind !== 'error' && (
              <>
                <div className="card" style={{ display: 'flex', flexWrap: 'wrap', gap: 14, alignItems: 'center', justifyContent: 'space-between' }}>
                  <div>
                    <div style={{ fontSize: '0.78rem', fontWeight: 700, color: 'var(--ink-secondary)' }}>
                      {t.matchedFormLabel}
                    </div>
                    <div style={{ fontSize: '1.15rem', fontWeight: 700 }}>
                      {incomeTemplate.title[language]}
                    </div>
                  </div>
                  {ocrOutcome?.kind === 'supported' && ocrOutcome.averageConfidence !== undefined && (
                    <span className="badge badge-teal">
                      {t.confidenceLabel}: {Math.round(ocrOutcome.averageConfidence * 100)}%
                    </span>
                  )}
                </div>

                {unknownFields.length > 0 && (
                  <div className="card" style={{ borderColor: '#F59E0B', background: '#FFFBEB' }}>
                    <div style={{ display: 'flex', gap: 10, alignItems: 'flex-start', marginBottom: 12 }}>
                      <HelpCircle size={22} color="#B45309" style={{ flexShrink: 0 }} />
                      <div>
                        <h2 style={{ fontSize: '1.05rem', color: '#78350F' }}>
                          {t.unknownFieldsTitle} ({unknownFields.length})
                        </h2>
                        <p style={{ margin: '4px 0 0', fontSize: '0.88rem', color: '#92400E' }}>
                          {t.unknownFieldsDesc}
                        </p>
                      </div>
                    </div>
                    <div style={{ display: 'grid', gap: 8 }}>
                      {unknownFields.map((uf) => (
                        <div
                          key={uf.id}
                          style={{
                            display: 'flex',
                            justifyContent: 'space-between',
                            alignItems: 'center',
                            gap: 10,
                            padding: '10px 12px',
                            borderRadius: 10,
                            background: '#FFFFFF',
                            border: '1px solid #FDE68A',
                          }}
                        >
                          <code style={{ fontSize: '0.85rem', color: '#78350F' }}>{uf.rawLine}</code>
                          <button
                            type="button"
                            className="btn btn-outline"
                            style={{ padding: '5px 10px', fontSize: '0.78rem' }}
                            onClick={() =>
                              setUnknownFields((prev) => prev.filter((x) => x.id !== uf.id))
                            }
                          >
                            <X size={14} />
                            {t.dismissLine}
                          </button>
                        </div>
                      ))}
                    </div>
                  </div>
                )}

                <div className="grid-2">
                  {fields.map((field, index) => {
                    const filled = isFieldFilled(field);
                    return (
                      <div key={field.definition.id} className="card" style={{ display: 'grid', gap: 10 }}>
                        <div style={{ display: 'flex', justifyContent: 'space-between', gap: 8, alignItems: 'center' }}>
                          <label
                            htmlFor={`field-${field.definition.id}`}
                            style={{ fontWeight: 700, fontSize: '0.96rem' }}
                          >
                            {field.definition.label[language]}
                          </label>
                          <span
                            className={`badge ${
                              field.definition.required
                                ? filled
                                  ? 'badge-emerald'
                                  : 'badge-amber'
                                : 'badge-navy'
                            }`}
                          >
                            {field.definition.required ? t.requiredTag : t.optionalTag}
                          </span>
                        </div>

                        {field.definition.inputType === 'multiline' ? (
                          <textarea
                            id={`field-${field.definition.id}`}
                            rows={2}
                            className="field-textarea"
                            value={field.userValue}
                            placeholder={field.definition.example[language]}
                            onChange={(e) => updateFieldValue(field.definition.id, e.target.value)}
                          />
                        ) : (
                          <input
                            id={`field-${field.definition.id}`}
                            type="text"
                            className="field-input"
                            value={field.userValue}
                            placeholder={field.definition.example[language]}
                            onChange={(e) => updateFieldValue(field.definition.id, e.target.value)}
                          />
                        )}

                        <div
                          style={{
                            display: 'flex',
                            justifyContent: 'space-between',
                            alignItems: 'center',
                            fontSize: '0.8rem',
                          }}
                        >
                          {!filled && field.definition.required ? (
                            <span style={{ color: 'var(--amber)', fontWeight: 600 }}>
                              {t.missingRequiredAlert}
                            </span>
                          ) : (
                            <span style={{ color: 'var(--ink-secondary)' }}>
                              {field.wasDetectedInScan && field.ocrConfidence
                                ? `OCR ${Math.round(field.ocrConfidence * 100)}%`
                                : ''}
                            </span>
                          )}
                          <button
                            type="button"
                            style={{
                              border: 'none',
                              background: 'transparent',
                              color: 'var(--teal-dark)',
                              fontWeight: 700,
                              cursor: 'pointer',
                            }}
                            onClick={() => {
                              setGuideIndex(index);
                              setScreen('guide');
                            }}
                          >
                            {t.navGuide} →
                          </button>
                        </div>
                      </div>
                    );
                  })}
                </div>

                <div className="btn-row">
                  <button
                    type="button"
                    className="btn btn-teal"
                    onClick={() => {
                      setGuideIndex(0);
                      setScreen('guide');
                    }}
                  >
                    <BookOpen size={18} />
                    {t.proceedGuideBtn}
                    <ArrowRight size={18} />
                  </button>
                </div>
              </>
            )}
          </div>
        )}

        {screen === 'guide' && activeField && (
          <div style={{ display: 'grid', gap: 18 }}>
            <div>
              <h1 style={{ fontSize: '1.45rem', marginBottom: 6 }}>{t.guideTitle}</h1>
              <p style={{ margin: 0, color: 'var(--ink-secondary)' }}>{t.guideSubtitle}</p>
            </div>

            <div style={{ display: 'flex', gap: 8, overflowX: 'auto', paddingBottom: 4 }}>
              {fields.map((f, idx) => {
                const filled = isFieldFilled(f);
                return (
                  <button
                    key={f.definition.id}
                    type="button"
                    className={`step-pill ${idx === guideIndex ? 'active' : ''}`}
                    onClick={() => {
                      stopSpeaking();
                      setIsSpeaking(false);
                      setGuideIndex(idx);
                    }}
                  >
                    <span
                      style={{
                        width: 8,
                        height: 8,
                        borderRadius: '50%',
                        background: filled ? 'var(--emerald)' : 'var(--amber)',
                      }}
                    />
                    {idx + 1}. {f.definition.label[language]}
                  </button>
                );
              })}
            </div>

            <div className="card" style={{ display: 'grid', gap: 18 }}>
              <div style={{ display: 'flex', justifyContent: 'space-between', flexWrap: 'wrap', gap: 12 }}>
                <div>
                  <span className="badge badge-navy" style={{ marginBottom: 8 }}>
                    {guideIndex + 1} / {fields.length} •{' '}
                    {activeField.definition.required ? t.requiredTag : t.optionalTag}
                  </span>
                  <h2 style={{ fontSize: '1.3rem' }}>{activeField.definition.label[language]}</h2>
                </div>

                {isSpeechSupported() && (
                  <div style={{ display: 'flex', alignItems: 'center', gap: 8, flexWrap: 'wrap' }}>
                    <span style={{ fontSize: '0.8rem', fontWeight: 600, color: 'var(--ink-secondary)' }}>
                      {t.voiceSpeedLabel}:
                    </span>
                    {[0.75, 1.0, 1.15].map((rate) => (
                      <button
                        key={rate}
                        type="button"
                        className={`lang-btn ${speechRate === rate ? 'active' : ''}`}
                        style={{
                          background: speechRate === rate ? 'var(--navy-primary)' : 'var(--muted)',
                          color: speechRate === rate ? '#fff' : 'var(--ink)',
                        }}
                        onClick={() => setSpeechRate(rate)}
                      >
                        {rate}x
                      </button>
                    ))}
                    <button
                      type="button"
                      className={`btn ${isSpeaking ? 'btn-navy' : 'btn-teal'}`}
                      onClick={() => handleSpeak(activeField.definition.voiceScript[language])}
                    >
                      {isSpeaking ? <Square size={16} /> : <Volume2 size={16} />}
                      {isSpeaking ? t.stopVoiceBtn : t.listenVoiceBtn}
                    </button>
                  </div>
                )}
              </div>

              <div className="grid-3">
                <div style={{ padding: 14, borderRadius: 12, background: 'var(--bg)', border: '1px solid var(--border)' }}>
                  <div style={{ fontSize: '0.78rem', fontWeight: 700, color: 'var(--navy-light)', marginBottom: 6 }}>
                    {t.explanationLabel}
                  </div>
                  <p style={{ margin: 0, fontSize: '0.92rem', lineHeight: 1.55 }}>
                    {activeField.definition.explanation[language]}
                  </p>
                </div>

                <div style={{ padding: 14, borderRadius: 12, background: '#F0FDFA', border: '1px solid #CCFBF1' }}>
                  <div style={{ fontSize: '0.78rem', fontWeight: 700, color: 'var(--teal-dark)', marginBottom: 6 }}>
                    {t.exampleLabel}
                  </div>
                  <p style={{ margin: 0, fontSize: '0.92rem', fontWeight: 600, color: '#064E47' }}>
                    {activeField.definition.example[language]}
                  </p>
                </div>

                <div style={{ padding: 14, borderRadius: 12, background: '#FFFBEB', border: '1px solid #FDE68A' }}>
                  <div style={{ fontSize: '0.78rem', fontWeight: 700, color: 'var(--amber)', marginBottom: 6 }}>
                    {t.tipLabel}
                  </div>
                  <p style={{ margin: 0, fontSize: '0.9rem', lineHeight: 1.5, color: '#78350F' }}>
                    {activeField.definition.tip[language]}
                  </p>
                </div>
              </div>

              <div>
                <label
                  htmlFor="active-guide-input"
                  style={{ display: 'block', fontWeight: 700, fontSize: '0.9rem', marginBottom: 8 }}
                >
                  {t.yourEntryLabel}
                </label>
                {activeField.definition.inputType === 'multiline' ? (
                  <textarea
                    id="active-guide-input"
                    rows={3}
                    className="field-textarea"
                    value={activeField.userValue}
                    placeholder={activeField.definition.example[language]}
                    onChange={(e) => updateFieldValue(activeField.definition.id, e.target.value)}
                  />
                ) : (
                  <input
                    id="active-guide-input"
                    type="text"
                    className="field-input"
                    value={activeField.userValue}
                    placeholder={activeField.definition.example[language]}
                    onChange={(e) => updateFieldValue(activeField.definition.id, e.target.value)}
                  />
                )}
              </div>

              <div style={{ display: 'flex', justifyContent: 'space-between', flexWrap: 'wrap', gap: 12 }}>
                <div className="btn-row">
                  <button
                    type="button"
                    className="btn btn-outline"
                    disabled={guideIndex === 0}
                    onClick={() => {
                      stopSpeaking();
                      setIsSpeaking(false);
                      setGuideIndex((i) => Math.max(0, i - 1));
                    }}
                  >
                    <ArrowLeft size={16} />
                    {t.prevFieldBtn}
                  </button>
                  <button
                    type="button"
                    className="btn btn-navy"
                    disabled={guideIndex >= fields.length - 1}
                    onClick={() => {
                      stopSpeaking();
                      setIsSpeaking(false);
                      setGuideIndex((i) => Math.min(fields.length - 1, i + 1));
                    }}
                  >
                    {t.nextFieldBtn}
                    <ArrowRight size={16} />
                  </button>
                </div>

                <button
                  type="button"
                  className="btn btn-teal"
                  onClick={() => {
                    stopSpeaking();
                    setIsSpeaking(false);
                    setScreen('checklist');
                  }}
                >
                  <ClipboardCheck size={18} />
                  {t.proceedChecklistBtn}
                  <ArrowRight size={18} />
                </button>
              </div>
            </div>
          </div>
        )}

        {screen === 'checklist' && (
          <div style={{ display: 'grid', gap: 18 }}>
            <div>
              <h1 style={{ fontSize: '1.45rem', marginBottom: 6 }}>{t.checklistTitle}</h1>
              <p style={{ margin: 0, color: 'var(--ink-secondary)' }}>{t.checklistSubtitle}</p>
            </div>

            <div className="card" style={{ display: 'grid', gap: 12 }}>
              <label htmlFor="authority-select" style={{ fontWeight: 700, fontSize: '0.92rem' }}>
                {t.authorityProfileLabel}
              </label>
              <select
                id="authority-select"
                className="field-select"
                value={authorityId}
                onChange={(e) => setAuthorityId(e.target.value)}
              >
                {KB.authorityProfiles.map((profile) => (
                  <option key={profile.id} value={profile.id}>
                    {profile.name[language]}
                  </option>
                ))}
              </select>

              <div
                style={{
                  display: 'flex',
                  flexWrap: 'wrap',
                  justifyContent: 'space-between',
                  gap: 10,
                  fontSize: '0.85rem',
                  color: 'var(--ink-secondary)',
                }}
              >
                <span>{selectedAuthority.note[language]}</span>
                <a
                  href={selectedAuthority.sourceUrl}
                  target="_blank"
                  rel="noreferrer"
                  style={{ color: 'var(--teal-dark)', fontWeight: 700 }}
                >
                  <Globe size={14} style={{ verticalAlign: 'text-bottom', marginRight: 4 }} />
                  {selectedAuthority.portalName} ({t.lastVerifiedLabel}:{' '}
                  {selectedAuthority.lastVerifiedDate})
                </a>
              </div>
            </div>

            <div style={{ display: 'grid', gap: 14 }}>
              {evaluatedDocs.map((doc) => {
                const isVerified = doc.rule.verificationStatus === 'verified';
                return (
                  <div key={doc.rule.id} className="card" style={{ display: 'grid', gap: 12 }}>
                    <div
                      style={{
                        display: 'flex',
                        justifyContent: 'space-between',
                        flexWrap: 'wrap',
                        gap: 8,
                        alignItems: 'center',
                      }}
                    >
                      <div style={{ display: 'flex', flexWrap: 'wrap', gap: 6 }}>
                        <span
                          className={`badge ${doc.isMandatory ? 'badge-crimson' : 'badge-navy'}`}
                        >
                          {doc.isMandatory ? t.mandatoryBadge : t.conditionalBadge}
                        </span>
                        <span className={`badge ${isVerified ? 'badge-emerald' : 'badge-amber'}`}>
                          {isVerified ? t.verifiedRuleBadge : t.provisionalRuleBadge}
                        </span>
                      </div>
                      <span style={{ fontSize: '0.78rem', color: 'var(--ink-secondary)' }}>
                        {doc.rule.issuingAuthority}
                      </span>
                    </div>

                    <div>
                      <h3 style={{ fontSize: '1.05rem', marginBottom: 4 }}>
                        {doc.rule.title[language]}
                      </h3>
                      <p style={{ margin: '0 0 6px', fontSize: '0.9rem', color: 'var(--ink-secondary)' }}>
                        {doc.rule.description[language]}
                      </p>
                      <div style={{ fontSize: '0.83rem', color: 'var(--navy-light)', fontWeight: 600 }}>
                        {doc.ruleReason[language]}
                      </div>
                      <div style={{ fontSize: '0.82rem', color: 'var(--ink-secondary)', marginTop: 4 }}>
                        <strong>{t.whereToGetLabel}:</strong> {doc.rule.whereToGet[language]}
                      </div>
                    </div>

                    <div className="btn-row">
                      {(
                        [
                          ['available', t.statusAvailable, 'badge-emerald'],
                          ['unavailable', t.statusMissing, 'badge-crimson'],
                          ['unchecked', t.statusUnchecked, 'badge-navy'],
                        ] as const
                      ).map(([statusKey, label]) => {
                        const selected = doc.availability === statusKey;
                        return (
                          <button
                            key={statusKey}
                            type="button"
                            className={`btn ${selected ? 'btn-navy' : 'btn-outline'}`}
                            style={{ padding: '7px 14px', fontSize: '0.84rem' }}
                            onClick={() =>
                              setAvailabilityMap((prev) => ({
                                ...prev,
                                [doc.rule.id]: statusKey,
                              }))
                            }
                          >
                            {label}
                          </button>
                        );
                      })}
                    </div>
                  </div>
                );
              })}
            </div>

            <div>
              <button
                type="button"
                className="btn btn-teal"
                onClick={() => setScreen('readiness')}
              >
                <FileCheck2 size={18} />
                {t.viewReadinessBtn}
                <ArrowRight size={18} />
              </button>
            </div>
          </div>
        )}

        {screen === 'readiness' && (
          <div style={{ display: 'grid', gap: 18 }}>
            <h1 style={{ fontSize: '1.45rem' }}>{t.readinessTitle}</h1>

            <div className="card" style={{ display: 'grid', gap: 18 }}>
              <div
                style={{
                  display: 'flex',
                  flexWrap: 'wrap',
                  alignItems: 'center',
                  justifyContent: 'space-between',
                  gap: 20,
                }}
              >
                <div style={{ display: 'flex', alignItems: 'center', gap: 18 }}>
                  <div
                    style={{
                      width: 96,
                      height: 96,
                      borderRadius: '50%',
                      background: `conic-gradient(${
                        readinessReport.status === 'READY'
                          ? '#047857'
                          : readinessReport.status === 'ALMOST_READY'
                            ? '#0D9488'
                            : '#B45309'
                      } ${readinessReport.readinessPercent * 3.6}deg, #E2E8F0 0deg)`,
                      display: 'grid',
                      placeItems: 'center',
                      flexShrink: 0,
                    }}
                  >
                    <div
                      style={{
                        width: 76,
                        height: 76,
                        borderRadius: '50%',
                        background: '#fff',
                        display: 'grid',
                        placeItems: 'center',
                        fontWeight: 800,
                        fontSize: '1.3rem',
                        color: 'var(--navy-primary)',
                      }}
                    >
                      {readinessReport.readinessPercent}%
                    </div>
                  </div>
                  <div>
                    <div style={{ fontSize: '0.82rem', fontWeight: 700, color: 'var(--ink-secondary)' }}>
                      {t.readinessScoreLabel}
                    </div>
                    <h2 style={{ fontSize: '1.25rem', margin: '4px 0 6px' }}>
                      {readinessReport.status === 'READY'
                        ? t.statusReady
                        : readinessReport.status === 'ALMOST_READY'
                          ? t.statusAlmostReady
                          : t.statusActionRequired}
                    </h2>
                    <span
                      className={`badge ${
                        readinessReport.status === 'READY'
                          ? 'badge-emerald'
                          : readinessReport.status === 'ALMOST_READY'
                            ? 'badge-teal'
                            : 'badge-amber'
                      }`}
                    >
                      {selectedAuthority.name[language]}
                    </span>
                  </div>
                </div>

                <div className="btn-row">
                  {isSpeechSupported() && (
                    <button
                      type="button"
                      className="btn btn-outline"
                      onClick={() =>
                        handleSpeak(
                          `${t.readinessScoreLabel}: ${readinessReport.readinessPercent} percent. ${readinessReport.actionSteps.join('. ')}`
                        )
                      }
                    >
                      {isSpeaking ? <Square size={16} /> : <Volume2 size={16} />}
                      {isSpeaking ? t.stopVoiceBtn : t.listenSummaryBtn}
                    </button>
                  )}
                  <button type="button" className="btn btn-navy" onClick={handleCopySummary}>
                    <Copy size={16} />
                    {copiedSummary ? t.copiedToast : t.copySummaryBtn}
                  </button>
                </div>
              </div>

              <div className="grid-2">
                <div style={{ padding: 14, borderRadius: 12, background: 'var(--bg)', border: '1px solid var(--border)' }}>
                  <div style={{ fontSize: '0.82rem', color: 'var(--ink-secondary)', fontWeight: 600 }}>
                    {t.fieldsFilledMetric}
                  </div>
                  <div style={{ fontSize: '1.5rem', fontWeight: 800, color: 'var(--navy-primary)' }}>
                    {readinessReport.filledRequiredFields} / {readinessReport.totalRequiredFields}
                  </div>
                </div>
                <div style={{ padding: 14, borderRadius: 12, background: 'var(--bg)', border: '1px solid var(--border)' }}>
                  <div style={{ fontSize: '0.82rem', color: 'var(--ink-secondary)', fontWeight: 600 }}>
                    {t.docsReadyMetric}
                  </div>
                  <div style={{ fontSize: '1.5rem', fontWeight: 800, color: 'var(--teal-dark)' }}>
                    {readinessReport.availableMandatoryDocs} / {readinessReport.totalMandatoryDocs}
                  </div>
                </div>
              </div>
            </div>

            <div className="card" style={{ display: 'grid', gap: 12 }}>
              <h2 style={{ fontSize: '1.1rem' }}>{t.actionStepsTitle}</h2>
              {readinessReport.actionSteps.map((step, idx) => (
                <div
                  key={idx}
                  style={{
                    display: 'flex',
                    alignItems: 'flex-start',
                    gap: 10,
                    padding: '10px 12px',
                    borderRadius: 10,
                    background: 'var(--bg)',
                    border: '1px solid var(--border)',
                  }}
                >
                  <CheckCircle2
                    size={18}
                    color={readinessReport.status === 'READY' ? '#047857' : '#0D9488'}
                    style={{ flexShrink: 0, marginTop: 2 }}
                  />
                  <span style={{ fontSize: '0.92rem' }}>{step}</span>
                </div>
              ))}

              <div className="btn-row" style={{ marginTop: 6 }}>
                <button
                  type="button"
                  className="btn btn-outline"
                  onClick={() => setScreen('review')}
                >
                  {t.quickFixFieldsBtn}
                </button>
                <button
                  type="button"
                  className="btn btn-teal"
                  onClick={() => setScreen('checklist')}
                >
                  {t.quickFixChecklistBtn}
                </button>
              </div>
            </div>
          </div>
        )}
      </main>

      <footer className="footer">
        <div className="footer-inner">
          <span>
            <strong>FormSaathi</strong> • Multilingual Government Form Accessibility Assistant
            (EN / తెలుగు / हिन्दी)
          </span>
          <a
            href="https://github.com/mansoorpattan2-wq/FormSaathi-AI"
            target="_blank"
            rel="noreferrer"
            style={{ color: 'var(--navy-primary)', fontWeight: 600 }}
          >
            GitHub Repository (Android + Web)
          </a>
        </div>
      </footer>
    </div>
  );
}
