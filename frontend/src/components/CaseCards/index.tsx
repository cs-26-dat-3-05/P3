import type { Case, CaseDetails } from "../../api/cases";
import type { Organizer } from "../../api/organizer";
import { useOrganizer } from "../../hooks/useOrganizer";
import { STATUS_MAP } from "../../constants/caseStatus";
import { formatAmount, formatDate } from "../../utils/format";
import { Container, Card, CardHeader, CardTable, TdRight } from "./style";

interface CardRow {
  label: string;
  id: string;
  value: string;
}

interface CardData {
  id: string;
  title: string;
  span: number;
  rows: CardRow[];
}

type Props = { caseData: Case; details: CaseDetails | null };

const EMPTY = "—";
const LOADING = "…";

/** The text shown when no correct account has been entered */
function getCorrectAccountText(caseData: Case): string {
  const step = STATUS_MAP[caseData.status].step;
  if (step < STATUS_MAP.BANK_DETAILS_RECEIVED.step) return "IKKE INDTASTET";
  return EMPTY;
}

/** The text shown until the payment date is available */
function getPaymentDateText(caseData: Case): string {
  const step = STATUS_MAP[caseData.status].step;
  if (step < STATUS_MAP.BANK_DETAILS_RECEIVED.step)
    return "AFVENTER KONTONUMMER";
  if (step < STATUS_MAP.RETRANSFERRED.step) return "AFVENTER UDBETALING";
  // TODO: Show the payment date when the backend returns it
  return EMPTY;
}

function buildCards(
  caseData: Case,
  details: CaseDetails | null,
  organizer: Organizer | null,
  organizerLoading: boolean,
): CardData[] {
  const organizerValue = (value: string | null | undefined) =>
    value == null && organizerLoading ? LOADING : value || EMPTY;

  return [
    {
      id: "case",
      title: "Sag",
      span: 1,
      rows: [
        {
          label: "OPRETTET",
          id: "createdAt",
          value: formatDate(caseData.createdAt),
        },
        {
          label: "ARRANGØR-ID",
          id: "organizerId",
          value: caseData.organizerId ?? EMPTY,
        },
        { label: "EVENT-ID", id: "eventId", value: caseData.eventId ?? EMPTY },
      ],
    },
    {
      id: "payment",
      title: "Betaling",
      span: 2,
      rows: [
        { label: "BELØB", id: "amount", value: formatAmount(caseData.amount) },
        {
          label: "FORKERT KONTONUMMER",
          id: "rejectedAccount",
          value: caseData.rejectedAccountNumber
            ? `${caseData.rejectedRegistrationNumber} / ${caseData.rejectedAccountNumber}`
            : EMPTY,
        },
        {
          label: "KORREKT KONTONUMMER",
          id: "correctAccount",
          value:
            details?.correctRegistrationNumber || details?.correctAccountNumber
              ? `${details.correctRegistrationNumber ?? ""} / ${details.correctAccountNumber ?? ""}`
              : getCorrectAccountText(caseData),
        },
        {
          label: "BETALINGSDATO",
          id: "paymentDate",
          value: getPaymentDateText(caseData),
        },
      ],
    },
    {
      id: "organizer",
      title: "Arrangør",
      span: 1,
      rows: [
        {
          label: "KONTAKTPERSON",
          id: "contact",
          value: organizerValue(details?.contact ?? organizer?.contact),
        },
        {
          label: "E-MAIL",
          id: "email",
          value: organizerValue(details?.email ?? organizer?.email),
        },
        {
          label: "TELEFON",
          id: "phone",
          value: organizerValue(details?.phone ?? organizer?.phone),
        },
      ],
    },
  ];
}

export default function CaseCards({ caseData, details }: Props) {
  const { organizer, loading: organizerLoading } = useOrganizer(
    caseData.organizerId,
  );
  const cards = buildCards(caseData, details, organizer, organizerLoading);

  const columns = cards.map((card) => `minmax(0, ${card.span}fr)`).join(" "); // e.g. minmax(0, 1fr) minmax(0, 2fr)

  return (
    <Container $columns={columns}>
      {cards.map((card) => (
        <Card key={card.id}>
          <CardHeader>{card.title}</CardHeader>
          <CardTable>
            <tbody>
              {card.rows.map((row) => (
                <tr key={row.id}>
                  <td>{row.label}</td>
                  <TdRight align="right">{row.value}</TdRight>
                </tr>
              ))}
            </tbody>
          </CardTable>
        </Card>
      ))}
    </Container>
  );
}
