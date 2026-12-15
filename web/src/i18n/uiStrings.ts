import type { AppLanguage } from '../types';

export type UiStrings = {
  appName: string;
  tagline: string;
  privacyBadge: string;
  navHome: string;
  navScanner: string;
  navReview: string;
  navGuide: string;
  navChecklist: string;
  navReadiness: string;
  heroTitle: string;
  heroSubtitle: string;
  scanFormCta: string;
  sampleIncomeCta: string;
  sampleReceiptCta: string;
  manualFillCta: string;
  supportedFormsTitle: string;
  supportedBadge: string;
  comingSoonBadge: string;
  privacyCardTitle: string;
  privacyCardDesc: string;
  androidRepoLabel: string;
  scannerTitle: string;
  scannerSubtitle: string;
  uploadPhotoTitle: string;
  uploadPhotoDesc: string;
  chooseImageBtn: string;
  builtInSamplesTitle: string;
  sampleIncomeTitle: string;
  sampleIncomeDesc: string;
  sampleReceiptTitle: string;
  sampleReceiptDesc: string;
  pasteTextTitle: string;
  pasteTextPlaceholder: string;
  parseTextBtn: string;
  ocrRunning: string;
  reviewTitle: string;
  matchedFormLabel: string;
  confidenceLabel: string;
  unknownFieldsTitle: string;
  unknownFieldsDesc: string;
  dismissLine: string;
  requiredTag: string;
  optionalTag: string;
  missingRequiredAlert: string;
  proceedGuideBtn: string;
  unsupportedTitle: string;
  unsupportedDesc: string;
  detectedHeaderLabel: string;
  rawOcrTextLabel: string;
  scanAnotherBtn: string;
  openManualGuideBtn: string;
  guideTitle: string;
  guideSubtitle: string;
  explanationLabel: string;
  exampleLabel: string;
  tipLabel: string;
  yourEntryLabel: string;
  listenVoiceBtn: string;
  stopVoiceBtn: string;
  voiceSpeedLabel: string;
  prevFieldBtn: string;
  nextFieldBtn: string;
  proceedChecklistBtn: string;
  checklistTitle: string;
  checklistSubtitle: string;
  authorityProfileLabel: string;
  lastVerifiedLabel: string;
  verifiedRuleBadge: string;
  provisionalRuleBadge: string;
  mandatoryBadge: string;
  conditionalBadge: string;
  whereToGetLabel: string;
  statusAvailable: string;
  statusMissing: string;
  statusUnchecked: string;
  viewReadinessBtn: string;
  readinessTitle: string;
  readinessScoreLabel: string;
  statusReady: string;
  statusAlmostReady: string;
  statusActionRequired: string;
  fieldsFilledMetric: string;
  docsReadyMetric: string;
  actionStepsTitle: string;
  listenSummaryBtn: string;
  copySummaryBtn: string;
  copiedToast: string;
  quickFixFieldsBtn: string;
  quickFixChecklistBtn: string;
};

export const UI_STRINGS: Record<AppLanguage, UiStrings> = {
  en: {
    appName: 'FormSaathi',
    tagline: 'Government Forms Made Simple. In Your Language.',
    privacyBadge: '100% On-Device Browser Processing • Zero Data Upload',
    navHome: 'Home',
    navScanner: 'Scanner',
    navReview: 'OCR Review',
    navGuide: 'Field Guide',
    navChecklist: 'Checklist',
    navReadiness: 'Readiness',
    heroTitle: 'Understand & prepare government forms without confusion.',
    heroSubtitle:
      'Scan printed forms directly in your browser, get plain-language field explanations and spoken guidance in English, Telugu, or Hindi, flag unfamiliar lines safely, and verify all required documents before visiting the counter.',
    scanFormCta: 'Scan or Upload Form',
    sampleIncomeCta: 'Try Sample Income Certificate',
    sampleReceiptCta: 'Test Unsupported Receipt Guard',
    manualFillCta: 'Open Manual Income Guide',
    supportedFormsTitle: 'Supported & Upcoming Forms',
    supportedBadge: 'Supported',
    comingSoonBadge: 'Unsupported (Coming Soon)',
    privacyCardTitle: 'Privacy by Design — Your details never leave your browser',
    privacyCardDesc:
      'OCR runs locally inside your browser via WebAssembly (Tesseract.js) and voice uses your browser SpeechSynthesis. Aadhaar numbers, income, and addresses are never sent to any backend.',
    androidRepoLabel: 'View Native Android (Kotlin + ML Kit) Source on GitHub',
    scannerTitle: 'Document Scanner',
    scannerSubtitle:
      'Upload a clear photo of your printed Income Certificate form, test with a built-in canvas sample, or paste form text.',
    uploadPhotoTitle: 'Scan / Upload Form Image',
    uploadPhotoDesc:
      'Supports JPG, PNG, or mobile camera capture. Processed locally in your browser.',
    chooseImageBtn: 'Select Photo / Take Picture',
    builtInSamplesTitle: 'Built-in Demonstration Samples (Rendered on Canvas & Scanned Live)',
    sampleIncomeTitle: 'Income Certificate (Form IC-2026)',
    sampleIncomeDesc:
      'Includes pre-filled applicant details, blank Annual Income, and an unknown line to test safety alerts.',
    sampleReceiptTitle: 'Supermarket Cash Receipt',
    sampleReceiptDesc:
      'Demonstrates the Unsupported Document guard when a non-government document is scanned.',
    pasteTextTitle: 'Or Paste Printed Form Text',
    pasteTextPlaceholder:
      'Example:\nApplicant Name: Ramesh Kumar Goud\nAnnual Income: 144000\nPurpose: College Scholarship',
    parseTextBtn: 'Analyze Pasted Text',
    ocrRunning: 'Running local browser OCR',
    reviewTitle: 'OCR Review & Field Extraction',
    matchedFormLabel: 'Detected Form',
    confidenceLabel: 'OCR Confidence',
    unknownFieldsTitle: 'Unrecognized Lines / Unknown Fields',
    unknownFieldsDesc:
      'FormSaathi never guesses unfamiliar lines. Verify these directly with your MeeSeva / Tehsildar counter clerk.',
    dismissLine: 'Dismiss',
    requiredTag: 'Required',
    optionalTag: 'Optional',
    missingRequiredAlert: 'Needs entry before submission',
    proceedGuideBtn: 'Continue to Field Guide & Voice',
    unsupportedTitle: 'Unsupported or Unrecognized Document',
    unsupportedDesc:
      'This document does not match a supported government form template. FormSaathi refuses to guess.',
    detectedHeaderLabel: 'Detected Headline',
    rawOcrTextLabel: 'Raw Extracted Text',
    scanAnotherBtn: 'Scan Another Document',
    openManualGuideBtn: 'Open Income Certificate Guide Manually',
    guideTitle: 'Multilingual Field Guide & Voice Assistant',
    guideSubtitle:
      'Step through each column in plain language, hear spoken guidance, and verify your entries.',
    explanationLabel: 'What to write',
    exampleLabel: 'Example',
    tipLabel: 'Avoid rejection tip',
    yourEntryLabel: 'Your Entry',
    listenVoiceBtn: 'Listen in Selected Language',
    stopVoiceBtn: 'Stop Voice',
    voiceSpeedLabel: 'Speed',
    prevFieldBtn: 'Previous Field',
    nextFieldBtn: 'Next Field',
    proceedChecklistBtn: 'Go to Document Checklist',
    checklistTitle: 'Authority Profile & Document Checklist',
    checklistSubtitle:
      'Select your issuing authority and confirm which supporting enclosures you have ready.',
    authorityProfileLabel: 'Issuing Authority Profile',
    lastVerifiedLabel: 'Rules verified',
    verifiedRuleBadge: 'Verified Official Rule',
    provisionalRuleBadge: 'Provisional Demo Rule',
    mandatoryBadge: 'Mandatory',
    conditionalBadge: 'Recommended / Conditional',
    whereToGetLabel: 'Where to get',
    statusAvailable: 'Have It',
    statusMissing: 'Missing',
    statusUnchecked: 'Not Checked',
    viewReadinessBtn: 'View Readiness Report',
    readinessTitle: 'Submission Readiness Report',
    readinessScoreLabel: 'Readiness Score',
    statusReady: 'Ready for Counter Submission',
    statusAlmostReady: 'Almost Ready — Minor Items Left',
    statusActionRequired: 'Action Required Before Visiting Counter',
    fieldsFilledMetric: 'Required Fields Filled',
    docsReadyMetric: 'Mandatory Documents Ready',
    actionStepsTitle: 'Prioritized Next Steps',
    listenSummaryBtn: 'Speak Readiness Summary',
    copySummaryBtn: 'Copy Summary',
    copiedToast: 'Copied to clipboard!',
    quickFixFieldsBtn: 'Fix Incomplete Fields',
    quickFixChecklistBtn: 'Update Document Checklist',
  },
  te: {
    appName: 'FormSaathi',
    tagline: 'ప్రభుత్వ ఫారాలు ఇక సులభం. మీ భాషలో.',
    privacyBadge: '100% మీ బ్రౌజర్‌లోనే ప్రాసెసింగ్ • డేటా అప్‌లోడ్ లేదు',
    navHome: 'హోమ్',
    navScanner: 'స్కానర్',
    navReview: 'సమీక్ష',
    navGuide: 'ఫీల్డ్ గైడ్',
    navChecklist: 'పత్రాలు',
    navReadiness: 'సిద్ధత',
    heroTitle: 'ప్రభుత్వ ఫారాలను గందరగోళం లేకుండా అర్థం చేసుకోండి & సిద్ధం చేయండి.',
    heroSubtitle:
      'మీ బ్రౌజర్‌లోనే ఫారాన్ని స్కాన్ చేయండి, తెలుగు, ఇంగ్లీష్ లేదా హిందీలో సరళమైన వివరణలు మరియు వాయిస్ మార్గదర్శనం పొందండి, తెలియని లైన్లను సురక్షితంగా గుర్తించండి.',
    scanFormCta: 'ఫారం స్కాన్ / అప్‌లోడ్ చేయండి',
    sampleIncomeCta: 'నమూనా ఆదాయ పత్రం పరీక్షించండి',
    sampleReceiptCta: 'మద్దతు లేని రసీదు పరీక్షించండి',
    manualFillCta: 'మాన్యువల్ గైడ్ తెరవండి',
    supportedFormsTitle: 'అందుబాటులో ఉన్న & రాబోయే ఫారాలు',
    supportedBadge: 'మద్దతు ఉంది',
    comingSoonBadge: 'మద్దతు లేదు (త్వరలో)',
    privacyCardTitle: 'గోప్యతకు ప్రాధాన్యం — మీ వివరాలు మీ బ్రౌజర్ దాటవు',
    privacyCardDesc:
      'OCR మీ బ్రౌజర్‌లోనే WebAssembly ద్వారా నడుస్తుంది. ఆధార్ నంబర్లు, ఆదాయం మరియు చిరునామా ఏ సర్వర్‌కు పంపబడవు.',
    androidRepoLabel: 'GitHubలో Android (Kotlin + ML Kit) సోర్స్ కోడ్ చూడండి',
    scannerTitle: 'డాక్యుమెంట్ స్కానర్',
    scannerSubtitle:
      'మీ ప్రింటెడ్ ఆదాయ ధృవీకరణ ఫారం ఫోటోను అప్‌లోడ్ చేయండి, లేదా అంతర్నిర్మిత నమూనాను పరీక్షించండి.',
    uploadPhotoTitle: 'ఫారం ఫోటో స్కాన్ / అప్‌లోడ్',
    uploadPhotoDesc: 'JPG, PNG లేదా మొబైల్ కెమెరా ఫోటోకు మద్దతు ఉంది.',
    chooseImageBtn: 'ఫోటో ఎంచుకోండి / తీయండి',
    builtInSamplesTitle: 'అంతర్నిర్మిత నమూనా పత్రాలు (కాన్వాస్ & లైవ్ OCR)',
    sampleIncomeTitle: 'ఆదాయ ధృవీకరణ పత్రం (Form IC-2026)',
    sampleIncomeDesc:
      'దరఖాస్తుదారు వివరాలు, ఖాళీ వార్షిక ఆదాయం మరియు గుర్తించని లైన్‌తో వస్తుంది.',
    sampleReceiptTitle: 'సూపర్ మార్కెట్ రసీదు',
    sampleReceiptDesc: 'ప్రభుత్వేతర పత్రాన్ని స్కాన్ చేసినప్పుడు రక్షణ హెచ్చరికను చూపిస్తుంది.',
    pasteTextTitle: 'లేదా ఫారం టెక్స్ట్ పేస్ట్ చేయండి',
    pasteTextPlaceholder:
      'ఉదాహరణ:\nApplicant Name: Ramesh Kumar Goud\nAnnual Income: 144000',
    parseTextBtn: 'టెక్స్ట్ విశ్లేషించండి',
    ocrRunning: 'బ్రౌజర్‌లో స్థానిక OCR నడుస్తోంది',
    reviewTitle: 'OCR సమీక్ష & వివరాల నిర్ధారణ',
    matchedFormLabel: 'గుర్తించిన ఫారం',
    confidenceLabel: 'OCR ఖచ్చితత్వం',
    unknownFieldsTitle: 'గుర్తించని లైన్లు / తెలియని ఫీల్డ్‌లు',
    unknownFieldsDesc:
      'FormSaathi తెలియని అంశాలను ఊహించదు. వీటిని మీసేవ / తహసీల్దార్ కౌంటర్‌లో నిర్ధారించుకోండి.',
    dismissLine: 'తొలగించు',
    requiredTag: 'తప్పనిసరి',
    optionalTag: 'ఐచ్ఛికం',
    missingRequiredAlert: 'సమర్పించే ముందు నింపాలి',
    proceedGuideBtn: 'ఫీల్డ్ గైడ్ & వాయిస్‌కు వెళ్లండి',
    unsupportedTitle: 'మద్దతు లేని లేదా గుర్తించని పత్రం',
    unsupportedDesc:
      'ఈ పత్రం ప్రస్తుతం మద్దతు ఉన్న ప్రభుత్వ ఫారాలకు సరిపోలడం లేదు.',
    detectedHeaderLabel: 'గుర్తించిన శీర్షిక',
    rawOcrTextLabel: 'వెలికితీసిన టెక్స్ట్',
    scanAnotherBtn: 'మరో పత్రాన్ని స్కాన్ చేయండి',
    openManualGuideBtn: 'ఆదాయ పత్రం గైడ్ మాన్యువల్‌గా తెరవండి',
    guideTitle: 'బహుభాషా ఫీల్డ్ గైడ్ & వాయిస్ అసిస్టెంట్',
    guideSubtitle: 'ప్రతి కాలమ్‌ను సరళమైన భాషలో తెలుసుకోండి మరియు వాయిస్ వినండి.',
    explanationLabel: 'ఏమి రాయాలి',
    exampleLabel: 'ఉదాహరణ',
    tipLabel: 'జాగ్రత్త సూచన',
    yourEntryLabel: 'మీ వివరాలు',
    listenVoiceBtn: 'వాయిస్ వినండి',
    stopVoiceBtn: 'ఆపండి',
    voiceSpeedLabel: 'వేగం',
    prevFieldBtn: 'మునుపటి ఫీల్డ్',
    nextFieldBtn: 'తదుపరి ఫీల్డ్',
    proceedChecklistBtn: 'పత్రాల చెక్‌లిస్ట్‌కు వెళ్లండి',
    checklistTitle: 'అధికార సంస్థ & పత్రాల చెక్‌లిస్ట్',
    checklistSubtitle: 'మీ అధికార సంస్థను ఎంచుకుని, సిద్ధంగా ఉన్న పత్రాలను గుర్తించండి.',
    authorityProfileLabel: 'అధికార సంస్థ ప్రొఫైల్',
    lastVerifiedLabel: 'నియమాలు ధృవీకరించిన తేదీ',
    verifiedRuleBadge: 'ధృవీకరించబడిన నియమం',
    provisionalRuleBadge: 'తాత్కాలిక డెమో నియమం',
    mandatoryBadge: 'తప్పనిసరి',
    conditionalBadge: 'సూచించబడినది',
    whereToGetLabel: 'ఎక్కడ పొందాలి',
    statusAvailable: 'ఉంది',
    statusMissing: 'లేదు',
    statusUnchecked: 'తనిఖీ చేయలేదు',
    viewReadinessBtn: 'సిద్ధత నివేదిక చూడండి',
    readinessTitle: 'సమర్పణ సిద్ధత నివేదిక',
    readinessScoreLabel: 'సిద్ధత స్కోరు',
    statusReady: 'సమర్పించడానికి సిద్ధంగా ఉంది',
    statusAlmostReady: 'దాదాపు సిద్ధం — చిన్న మార్పులు మిగిలాయి',
    statusActionRequired: 'కౌంటర్‌కు వెళ్లే ముందు చర్య అవసరం',
    fieldsFilledMetric: 'నింపిన తప్పనిసరి ఫీల్డ్‌లు',
    docsReadyMetric: 'సిద్ధమైన తప్పనిసరి పత్రాలు',
    actionStepsTitle: 'తదుపరి ముఖ్యమైన చర్యలు',
    listenSummaryBtn: 'నివేదికను వినండి',
    copySummaryBtn: 'సారాంశం కాపీ చేయండి',
    copiedToast: 'క్లిప్‌బోర్డ్‌కు కాపీ అయింది!',
    quickFixFieldsBtn: 'ఖాళీ ఫీల్డ్‌లు నింపండి',
    quickFixChecklistBtn: 'చెక్‌లిస్ట్ మార్చండి',
  },
  hi: {
    appName: 'FormSaathi',
    tagline: 'सरकारी फॉर्म अब आसान। आपकी भाषा में।',
    privacyBadge: '100% ब्राउज़र में प्रोसेसिंग • कोई डेटा अपलोड नहीं',
    navHome: 'होम',
    navScanner: 'स्कैनर',
    navReview: 'समीक्षा',
    navGuide: 'फ़ील्ड गाइड',
    navChecklist: 'दस्तावेज़',
    navReadiness: 'तैयारी',
    heroTitle: 'बिना उलझन के सरकारी फॉर्म समझें और तैयार करें।',
    heroSubtitle:
      'अपने ब्राउज़र में फॉर्म स्कैन करें, हिंदी, तेलुगु या अंग्रेजी में सरल विवरण और आवाज़ मार्गदर्शन पाएं, अनजान पंक्तियों को सुरक्षित रूप से पहचानें और सभी आवश्यक दस्तावेज़ जांचें।',
    scanFormCta: 'फॉर्म स्कैन / अपलोड करें',
    sampleIncomeCta: 'नमूना आय प्रमाण पत्र आज़माएं',
    sampleReceiptCta: 'असमर्थित रसीद गार्ड जांचें',
    manualFillCta: 'मैन्युअल आय फॉर्म गाइड खोलें',
    supportedFormsTitle: 'समर्थित एवं आगामी फॉर्म',
    supportedBadge: 'समर्थित',
    comingSoonBadge: 'असमर्थित (जल्द आ रहा है)',
    privacyCardTitle: 'गोपनीयता सर्वोपरि — आपकी जानकारी ब्राउज़र से बाहर नहीं जाती',
    privacyCardDesc:
      'OCR सीधे आपके ब्राउज़र में WebAssembly द्वारा चलता है। आधार नंबर, आय और पता किसी सर्वर पर नहीं भेजा जाता।',
    androidRepoLabel: 'GitHub पर Android (Kotlin + ML Kit) कोड देखें',
    scannerTitle: 'दस्तावेज़ स्कैनर',
    scannerSubtitle:
      'अपने आय प्रमाण पत्र फॉर्म की साफ फोटो अपलोड करें, बिल्ट-इन नमूना आज़माएं, या टेक्स्ट पेस्ट करें।',
    uploadPhotoTitle: 'फॉर्म फोटो स्कैन / अपलोड करें',
    uploadPhotoDesc: 'JPG, PNG या मोबाइल कैमरा कैप्चर समर्थित है।',
    chooseImageBtn: 'फोटो चुनें / खींचें',
    builtInSamplesTitle: 'बिल्ट-इन डेमो नमूने (कैनवास रेंडर + लाइव OCR)',
    sampleIncomeTitle: 'आय प्रमाण पत्र (Form IC-2026)',
    sampleIncomeDesc:
      'आवेदक विवरण, खाली वार्षिक आय और एक अज्ञात पंक्ति के साथ सुरक्षा जांच दिखाता है।',
    sampleReceiptTitle: 'सुपरमार्केट कैश रसीद',
    sampleReceiptDesc: 'गैर-सरकारी दस्तावेज़ स्कैन करने पर असमर्थित फॉर्म चेतावनी दिखाता है।',
    pasteTextTitle: 'या फॉर्म टेक्स्ट पेस्ट करें',
    pasteTextPlaceholder:
      'उदाहरण:\nApplicant Name: Ramesh Kumar Goud\nAnnual Income: 144000',
    parseTextBtn: 'पेस्ट किया गया टेक्स्ट जांचें',
    ocrRunning: 'ब्राउज़र में स्थानीय OCR चल रहा है',
    reviewTitle: 'OCR समीक्षा एवं फ़ील्ड निष्कर्षण',
    matchedFormLabel: 'पहचाना गया फॉर्म',
    confidenceLabel: 'OCR सटीकता',
    unknownFieldsTitle: 'अज्ञात पंक्तियाँ / अपरिचित फ़ील्ड',
    unknownFieldsDesc:
      'FormSaathi अनजान पंक्तियों का अनुमान नहीं लगाता। इन्हें अपने मीसेवा / तहसील काउंटर पर जांचें।',
    dismissLine: 'हटाएं',
    requiredTag: 'अनिवार्य',
    optionalTag: 'वैकल्पिक',
    missingRequiredAlert: 'जमा करने से पहले भरना आवश्यक',
    proceedGuideBtn: 'फ़ील्ड गाइड और वॉइस पर जाएं',
    unsupportedTitle: 'असमर्थित या अपरिचित दस्तावेज़',
    unsupportedDesc:
      'यह दस्तावेज़ किसी समर्थित सरकारी फॉर्म से मेल नहीं खाता। FormSaathi गलत अनुमान नहीं लगाता।',
    detectedHeaderLabel: 'पहचाना गया शीर्षक',
    rawOcrTextLabel: 'निकाला गया टेक्स्ट',
    scanAnotherBtn: 'दूसरा दस्तावेज़ स्कैन करें',
    openManualGuideBtn: 'आय प्रमाण पत्र गाइड मैन्युअल खोलें',
    guideTitle: 'बहुभाषी फ़ील्ड गाइड एवं वॉइस असिस्टेंट',
    guideSubtitle: 'हर कॉलम को सरल भाषा में समझें, आवाज़ सुनें और विवरण सुधारें।',
    explanationLabel: 'क्या लिखना है',
    exampleLabel: 'उदाहरण',
    tipLabel: 'अस्वीकृति से बचने की सलाह',
    yourEntryLabel: 'आपकी प्रविष्टि',
    listenVoiceBtn: 'आवाज़ में सुनें',
    stopVoiceBtn: 'रोकें',
    voiceSpeedLabel: 'गति',
    prevFieldBtn: 'पिछला फ़ील्ड',
    nextFieldBtn: 'अगला फ़ील्ड',
    proceedChecklistBtn: 'दस्तावेज़ चेकलिस्ट पर जाएं',
    checklistTitle: 'प्राधिकरण प्रोफ़ाइल एवं दस्तावेज़ चेकलिस्ट',
    checklistSubtitle: 'अपना प्राधिकरण चुनें और उपलब्ध सहायक दस्तावेज़ चिह्नित करें।',
    authorityProfileLabel: 'जारी करने वाला प्राधिकरण',
    lastVerifiedLabel: 'नियम सत्यापित',
    verifiedRuleBadge: 'सत्यापित आधिकारिक नियम',
    provisionalRuleBadge: 'अस्थायी डेमो नियम',
    mandatoryBadge: 'अनिवार्य',
    conditionalBadge: 'अनुशंसित / सशर्त',
    whereToGetLabel: 'कहाँ से प्राप्त करें',
    statusAvailable: 'उपलब्ध है',
    statusMissing: 'अनुपलब्ध',
    statusUnchecked: 'जांच नहीं हुई',
    viewReadinessBtn: 'तैयारी रिपोर्ट देखें',
    readinessTitle: 'आवेदन तैयारी रिपोर्ट',
    readinessScoreLabel: 'तैयारी स्कोर',
    statusReady: 'काउंटर पर जमा करने के लिए तैयार',
    statusAlmostReady: 'लगभग तैयार — कुछ विवरण बाकी',
    statusActionRequired: 'काउंटर जाने से पहले कार्रवाई आवश्यक',
    fieldsFilledMetric: 'भरे गए अनिवार्य फ़ील्ड',
    docsReadyMetric: 'तैयार अनिवार्य दस्तावेज़',
    actionStepsTitle: 'प्राथमिक अगले कदम',
    listenSummaryBtn: 'सारांश सुनें',
    copySummaryBtn: 'सारांश कॉपी करें',
    copiedToast: 'क्लिपबोर्ड पर कॉपी हो गया!',
    quickFixFieldsBtn: 'अधूरे फ़ील्ड भरें',
    quickFixChecklistBtn: 'चेकलिस्ट अपडेट करें',
  },
};
