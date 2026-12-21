import { useQuery, useQueryClient } from "@tanstack/react-query";
import { casesApi, type Case } from "../api/cases";

/** Fetches a single case */
export function useCase(caseId: number) {
  const queryClient = useQueryClient();

  const { data, isLoading, error } = useQuery({
    queryKey: ["cases", caseId],
    queryFn: () => casesApi.getById(caseId),
    // skip the request if the id isn't a number
    enabled: Number.isFinite(caseId),
    // show the case from the list, if it's there, until the request is done
    initialData: () =>
      queryClient.getQueryData<Case[]>(["cases"])?.find((c) => c.id === caseId),
  });

  return { caseData: data, loading: isLoading, error };
}
