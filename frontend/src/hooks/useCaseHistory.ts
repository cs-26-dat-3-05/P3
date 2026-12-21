import { queryOptions, useQuery } from "@tanstack/react-query";
import { casesApi } from "../api/cases";

/** The query for a case's history, also used to fetch the history of many cases at once */
export const caseHistoryQuery = (caseId: number) =>
  queryOptions({
    queryKey: ["cases", caseId, "history"],
    queryFn: () => casesApi.getHistory(caseId),
    enabled: Number.isFinite(caseId),
  });

/** Fetches the status history of a case */
export function useCaseHistory(caseId: number) {
  const { data, isLoading, error } = useQuery(caseHistoryQuery(caseId));
  return { history: data ?? [], loading: isLoading, error };
}
