import KpiCards from "../../components/KpiCard";
import Sagsoversigt from "../../components/Sagsoversigt/index";
import { Heading } from "./style";

export function OverviewPage() {
  return (
    <>
      <Heading>Aktive sager</Heading>
      <KpiCards />
      <Sagsoversigt />
    </>
  );
}
