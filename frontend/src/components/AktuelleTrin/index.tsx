import type { Case } from "../../api/cases";
import type { CaseHistoryEntry } from "../../api/cases";
import { STATUS_MAP } from "../../constants/caseStatus";
import { useCaseHistory } from "../../hooks/useCaseHistory";
import { formatDate } from "../../utils/format";
import {
  Card,
  StepHeader,
  HeaderLabel,
  HeaderTitle,
  StepRow,
  StepCircle,
  StepText,
  StepTitle,
  StepDescription,
  StepDate,
} from "./style";

export interface Step {
  number: number;
  title: string;
  description?: string;
  date?: string;
  status: "done" | "current" | "upcoming";
}

const STEP_DEFINITIONS: {
  title: string;
  description?: string;
  doneAt: Case["status"];
}[] = [
  {
    title: STATUS_MAP.REGISTERED.label,
    description: "Registreret automatisk fra Danske Banks kontoudtog",
    doneAt: "REGISTERED",
  },
  {
    title: STATUS_MAP.ORGANIZER_IDENTIFIED.label,
    description: "Kontaktoplysninger kontrolleret, herunder e-mail",
    doneAt: "ORGANIZER_IDENTIFIED",
  },
  {
    title: STATUS_MAP.BANK_DETAILS_REQUESTED.label,
    description: "Automatisk mail sendt",
    doneAt: "BANK_DETAILS_REQUESTED",
  },
  {
    title: STATUS_MAP.BANK_DETAILS_RECEIVED.label,
    doneAt: "BANK_DETAILS_RECEIVED",
  },
  {
    title: STATUS_MAP.RETRANSFERRED.label,
    doneAt: "RETRANSFERRED",
  },
];

/** Finds the latest time the case got the given status */
function findLatestEntry(
  history: CaseHistoryEntry[],
  status: Case["status"],
): CaseHistoryEntry | undefined {
  return history
    .filter((entry) => entry.status === status)
    .reduce<
      CaseHistoryEntry | undefined
    >((latest, entry) => (!latest || entry.createdAt > latest.createdAt ? entry : latest), undefined);
}

/** Finds the state of each step. The current step is the first one that isn't done */
function buildSteps(caseData: Case, history: CaseHistoryEntry[]): Step[] {
  const currentStatusStep = STATUS_MAP[caseData.status].step;
  let currentAssigned = false;

  return STEP_DEFINITIONS.map((def, index) => {
    const isDone = currentStatusStep >= STATUS_MAP[def.doneAt].step;

    let status: Step["status"];
    if (isDone) {
      status = "done";
    } else if (!currentAssigned) {
      status = "current";
      currentAssigned = true;
    } else {
      status = "upcoming";
    }

    let date: string | undefined;
    if (isDone) {
      const entry = findLatestEntry(history, def.doneAt);
      if (entry) date = formatDate(entry.createdAt);
      // the first step uses the creation date if the history is empty
      else if (index === 0) date = formatDate(caseData.createdAt);
    }

    return {
      number: index + 1,
      title: def.title,
      description: isDone ? def.description : undefined,
      date,
      status,
    };
  });
}

type Props = { caseData: Case };

/** Shows how far a case has come */
export default function AktuelleTrin({ caseData }: Props) {
  const { history } = useCaseHistory(caseData.id);

  const steps = buildSteps(caseData, history);
  const totalSteps = steps.length;
  const currentStep = steps.find((step) => step.status === "current");

  return (
    <Card>
      <StepHeader>
        <div>
          <HeaderLabel>AKTUELLE TRIN</HeaderLabel>
          <HeaderTitle>
            {currentStep?.title ?? "Sagen er afsluttet"}
          </HeaderTitle>
        </div>
        <span>
          TRIN {currentStep?.number ?? totalSteps} / {totalSteps}
        </span>
      </StepHeader>

      {steps.map((step) => (
        <StepRow key={step.number}>
          <StepCircle $status={step.status}>
            {step.status === "done" ? "✓" : step.number}
          </StepCircle>
          <StepText>
            <StepTitle $status={step.status}>{step.title}</StepTitle>
            {step.description && (
              <StepDescription>{step.description}</StepDescription>
            )}
          </StepText>
          <StepDate>{step.date}</StepDate>
        </StepRow>
      ))}
    </Card>
  );
}
