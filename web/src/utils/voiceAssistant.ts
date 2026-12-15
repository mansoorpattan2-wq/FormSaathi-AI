import type { AppLanguage } from '../types';

const LOCALE_MAP: Record<AppLanguage, string[]> = {
  en: ['en-IN', 'en-US', 'en-GB', 'en'],
  te: ['te-IN', 'te'],
  hi: ['hi-IN', 'hi'],
};

export function isSpeechSupported(): boolean {
  return typeof window !== 'undefined' && 'speechSynthesis' in window;
}

export function stopSpeaking(): void {
  if (!isSpeechSupported()) return;
  window.speechSynthesis.cancel();
}

export function hasVoiceForLanguage(language: AppLanguage): boolean {
  if (!isSpeechSupported()) return false;
  const voices = window.speechSynthesis.getVoices();
  if (voices.length === 0) return true; // Voices load asynchronously on some browsers
  const targets = LOCALE_MAP[language];
  return voices.some((v) =>
    targets.some((t) => v.lang.toLowerCase().startsWith(t.toLowerCase()))
  );
}

export function speakText(
  text: string,
  language: AppLanguage,
  rate: number,
  onStart?: () => void,
  onEnd?: () => void,
  onError?: (msg: string) => void
): void {
  if (!isSpeechSupported()) {
    onError?.('Web Speech API is not supported in this browser.');
    return;
  }

  window.speechSynthesis.cancel();
  const utterance = new SpeechSynthesisUtterance(text);
  const voices = window.speechSynthesis.getVoices();
  const targets = LOCALE_MAP[language];

  const matchedVoice =
    voices.find((v) => targets.some((t) => v.lang.toLowerCase() === t.toLowerCase())) ??
    voices.find((v) => targets.some((t) => v.lang.toLowerCase().startsWith(t.toLowerCase())));

  if (matchedVoice) {
    utterance.voice = matchedVoice;
    utterance.lang = matchedVoice.lang;
  } else {
    utterance.lang = targets[0];
  }

  utterance.rate = rate;
  utterance.onstart = () => onStart?.();
  utterance.onend = () => onEnd?.();
  utterance.onerror = () => {
    onEnd?.();
  };

  window.speechSynthesis.speak(utterance);
}
