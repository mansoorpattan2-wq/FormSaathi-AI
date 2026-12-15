import type {
  AppLanguage,
  DetectedField,
  DocumentAvailability,
  EvaluatedDocument,
  FormTemplate,
  LocalizedText,
  ReadinessReport,
  ReadinessStatus,
  RequiredDocumentRule,
} from '../types';
import { isFieldFilled } from './formParser';

function evaluateRule(
  rule: RequiredDocumentRule,
  purpose: string,
  occupation: string,
  annualIncome: string,
  rationCard: string,
  authorityId: string
): { isMandatory: boolean; reason: LocalizedText } {
  switch (rule.mandatoryRule) {
    case 'always':
      return {
        isMandatory: true,
        reason: {
          en: 'Verified baseline requirement for Income Certificate applications.',
          te: 'ఆదాయ ధృవీకరణ దరఖాస్తులకు ధృవీకరించబడిన ప్రాథమిక అవసరం.',
          hi: 'आय प्रमाण पत्र आवेदन के लिए सत्यापित बुनियादी आवश्यकता।',
        },
      };

    case 'always_or_family': {
      const isTgOrAp = authorityId === 'tg_meeseva' || authorityId === 'ap_sachivalayam';
      const hasRationNumber =
        rationCard.trim().length > 0 &&
        !rationCard.toLowerCase().includes('not') &&
        !rationCard.toLowerCase().includes('no');
      if (isTgOrAp || hasRationNumber) {
        return {
          isMandatory: true,
          reason: {
            en: 'Required under selected authority profile (or because a Ration/Rice Card number was entered).',
            te: 'ఎంచుకున్న అధికార సంస్థ ప్రొఫైల్ ప్రకారం (లేదా రేషన్/రైస్ కార్డ్ నంబర్ వల్ల) అవసరం.',
            hi: 'चयनित प्राधिकरण प्रोफ़ाइल (या राशन कार्ड नंबर दर्ज होने) के अनुसार आवश्यक।',
          },
        };
      }
      return {
        isMandatory: false,
        reason: {
          en: 'Recommended if your household has a Ration Card; otherwise provide Address Proof.',
          te: 'మీ కుటుంబానికి రేషన్ కార్డు ఉంటే జత చేయడం మంచిది; లేకపోతే చిరునామా రుజువు ఇవ్వండి.',
          hi: 'परिवार के पास राशन कार्ड होने पर अनुशंसित; अन्यथा पते का अन्य प्रमाण दें।',
        },
      };
    }

    case 'if_income_or_occupation': {
      const isSalariedOrBusiness = [
        'salary',
        'salaried',
        'employee',
        'assistant',
        'job',
        'private',
        'govt',
        'shop',
        'business',
      ].some((kw) => occupation.includes(kw));
      const hasIncome = /\d/.test(annualIncome);
      if (isSalariedOrBusiness) {
        return {
          isMandatory: true,
          reason: {
            en: 'Provisional rule: employment/business occupation typically requires salary slip or income proof.',
            te: 'తాత్కాలిక నియమం: ఉద్యోగం/వ్యాపారం ఉన్నందున జీతం స్లిప్ లేదా ఆదాయ రుజువు అవసరం కావచ్చు.',
            hi: 'अस्थायी नियम: नौकरी/व्यापार के लिए प्रायः वेतन पर्ची या आय प्रमाण मांगा जाता है।',
          },
        };
      }
      if (hasIncome) {
        return {
          isMandatory: false,
          reason: {
            en: 'Provisional rule: carry supporting income proof if requested during field verification.',
            te: 'తాత్కాలిక నియమం: తనిఖీ సమయంలో అడిగితే చూపడానికి ఆదాయ రుజువు సిద్ధంగా ఉంచుకోండి.',
            hi: 'अस्थायी नियम: यदि सत्यापन के समय मांगा जाए तो आय का प्रमाण साथ रखें।',
          },
        };
      }
      return {
        isMandatory: false,
        reason: {
          en: 'Provisional rule: depends on occupation and annual income details.',
          te: 'తాత్కాలిక నియమం: వృత్తి మరియు ఆదాయ వివరాలపై ఆధారపడి ఉంటుంది.',
          hi: 'अस्थायी नियम: व्यवसाय और वार्षिक आय विवरण पर निर्भर करता है।',
        },
      };
    }

    case 'if_student_purpose': {
      const isEducationPurpose = [
        'scholar',
        'college',
        'school',
        'fee',
        'reimbursement',
        'student',
        'education',
        'study',
      ].some((kw) => purpose.includes(kw));
      if (isEducationPurpose) {
        return {
          isMandatory: false,
          reason: {
            en: 'Provisional recommendation: Purpose mentions Scholarship/College—carry Bonafide/Fee Receipt if requested locally.',
            te: 'తాత్కాలిక సూచన: స్కాలర్‌షిప్/కళాశాల ఉద్దేశ్యం ఉన్నందున స్థానికంగా అడిగితే బోనఫైడ్ సిద్ధంగా ఉంచుకోండి.',
            hi: 'अस्थायी सुझाव: उद्देश्य में छात्रवृत्ति/कॉलेज है—स्थानीय स्तर पर मांगे जाने पर बोनाफाइड साथ रखें।',
          },
        };
      }
      return {
        isMandatory: false,
        reason: {
          en: 'Provisional rule: only relevant if applying for student scholarship or fee reimbursement.',
          te: 'తాత్కాలిక నియమం: విద్యార్థి స్కాలర్‌షిప్ కోసం దరఖాస్తు చేస్తేనే ఉపయోగపడుతుంది.',
          hi: 'अस्थायी नियम: केवल छात्रवृत्ति या शुल्क प्रतिपूर्ति के लिए प्रासंगिक।',
        },
      };
    }

    default:
      return {
        isMandatory: false,
        reason: {
          en: 'Supporting document.',
          te: 'సహాయక పత్రం.',
          hi: 'सहायक दस्तावेज़।',
        },
      };
  }
}

export function evaluateDocuments(
  template: FormTemplate,
  fields: DetectedField[],
  availabilityMap: Record<string, DocumentAvailability>,
  authorityId: string = 'tg_meeseva'
): EvaluatedDocument[] {
  const valuesById = new Map(fields.map((f) => [f.definition.id, f.userValue.trim()]));
  const purpose = (valuesById.get('purpose') ?? '').toLowerCase();
  const occupation = (valuesById.get('occupation') ?? '').toLowerCase();
  const annualIncome = valuesById.get('annual_income') ?? '';
  const rationCard = valuesById.get('ration_card_number') ?? '';

  return template.requiredDocuments
    .filter(
      (rule) =>
        rule.applicableAuthorityIds.length === 0 ||
        rule.applicableAuthorityIds.includes(authorityId)
    )
    .map((rule) => {
      const { isMandatory, reason } = evaluateRule(
        rule,
        purpose,
        occupation,
        annualIncome,
        rationCard,
        authorityId
      );
      return {
        rule,
        isMandatory,
        ruleReason: reason,
        availability: availabilityMap[rule.id] ?? 'unchecked',
      };
    });
}

export function generateReadinessReport(
  language: AppLanguage,
  fields: DetectedField[],
  evaluatedDocs: EvaluatedDocument[],
  activeUnknownFieldsCount: number
): ReadinessReport {
  const requiredFields = fields.filter((f) => f.definition.required);
  const incompleteRequired = requiredFields.filter((f) => !isFieldFilled(f));
  const filledRequiredCount = requiredFields.length - incompleteRequired.length;

  const mandatoryDocs = evaluatedDocs.filter((d) => d.isMandatory);
  const availableMandatoryDocs = mandatoryDocs.filter((d) => d.availability === 'available').length;
  const missingMandatoryDocs = mandatoryDocs.filter((d) => d.availability === 'unavailable');
  const missingOptionalDocs = evaluatedDocs.filter(
    (d) => !d.isMandatory && d.availability === 'unavailable'
  );
  const uncheckedDocs = evaluatedDocs.filter((d) => d.availability === 'unchecked');

  const fieldScore =
    requiredFields.length === 0 ? 50 : (filledRequiredCount / requiredFields.length) * 50;
  const docScore =
    mandatoryDocs.length === 0 ? 50 : (availableMandatoryDocs / mandatoryDocs.length) * 50;
  const rawPercent = Math.max(0, Math.min(100, Math.round(fieldScore + docScore)));

  let status: ReadinessStatus = 'ACTION_REQUIRED';
  if (
    incompleteRequired.length === 0 &&
    missingMandatoryDocs.length === 0 &&
    mandatoryDocs.every((d) => d.availability === 'available')
  ) {
    status = 'READY';
  } else if (missingMandatoryDocs.length === 0 && incompleteRequired.length <= 1) {
    status = 'ALMOST_READY';
  }

  const uncheckedMandatoryCount = mandatoryDocs.filter(
    (d) => d.availability === 'unchecked'
  ).length;
  const actionSteps: string[] = [];

  for (const field of incompleteRequired) {
    const label = field.definition.label[language];
    actionSteps.push(
      language === 'en'
        ? `Fill in mandatory field: ${label}`
        : language === 'te'
          ? `తప్పనిసరి ఫీల్డ్ నింపండి: ${label}`
          : `अनिवार्य कॉलम भरें: ${label}`
    );
  }

  for (const doc of missingMandatoryDocs) {
    const title = doc.rule.title[language];
    const where = doc.rule.whereToGet[language];
    actionSteps.push(
      language === 'en'
        ? `Obtain missing document: ${title} (${where})`
        : language === 'te'
          ? `లేని పత్రాన్ని సిద్ధం చేయండి: ${title} (${where})`
          : `अनुपलब्ध दस्तावेज़ प्राप्त करें: ${title} (${where})`
    );
  }

  if (uncheckedMandatoryCount > 0) {
    actionSteps.push(
      language === 'en'
        ? `Confirm availability of ${uncheckedMandatoryCount} unchecked mandatory document(s) in the checklist.`
        : language === 'te'
          ? `చెక్‌లిస్ట్‌లో ఇంకా తనిఖీ చేయని ${uncheckedMandatoryCount} తప్పనిసరి పత్రాలను నిర్ధారించండి.`
          : `चेकलिस्ट में ${uncheckedMandatoryCount} अपरीक्षित अनिवार्य दस्तावेज़ों की पुष्टि करें।`
    );
  }

  if (activeUnknownFieldsCount > 0) {
    actionSteps.push(
      language === 'en'
        ? `Verify ${activeUnknownFieldsCount} unrecognized form line(s) at the Revenue / Citizen Service desk before submission.`
        : language === 'te'
          ? `సమర్పించే ముందు కౌంటర్‌లో ${activeUnknownFieldsCount} గుర్తించని ఫారం అంశాలను నిర్ధారించుకోండి.`
          : `जमा करने से पहले काउंटर पर ${activeUnknownFieldsCount} अज्ञात पंक्तियों की पुष्टि करें।`
    );
  }

  if (actionSteps.length === 0) {
    actionSteps.push(
      language === 'en'
        ? 'Everything looks complete! Carry originals and photocopies to your Revenue / Citizen Service counter.'
        : language === 'te'
          ? 'అన్నీ సిద్ధంగా ఉన్నాయి! అసలు పత్రాలు మరియు జిరాక్స్ కాపీలతో మీ సేవా కేంద్రానికి వెళ్లండి.'
          : 'सब कुछ तैयार है! मूल दस्तावेज़ और फोटोकॉपी लेकर अपने जनसेवा या तहसील कार्यालय जाएं।'
    );
  }

  return {
    readinessPercent: rawPercent,
    status,
    filledRequiredFields: filledRequiredCount,
    totalRequiredFields: requiredFields.length,
    availableMandatoryDocs,
    totalMandatoryDocs: mandatoryDocs.length,
    missingMandatoryDocs,
    missingOptionalDocs,
    uncheckedDocs,
    incompleteRequiredFields: incompleteRequired,
    activeUnknownFieldsCount,
    actionSteps,
  };
}
