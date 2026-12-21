import { useMutation, useQuery, useQueryClient } from "@tanstack/react-query";
import { casesApi, type UpdateCaseDetails } from "../api/cases";

/** Fetches the corrected details of a case */
export function useCaseDetails(caseId: number) {
  const { data, isLoading, error } = useQuery({
    queryKey: ["cases", caseId, "details"],
    queryFn: () => casesApi.getDetails(caseId),
    enabled: Number.isFinite(caseId),
    staleTime: 60_000,
  });

  return { details: data ?? null, loading: isLoading, error };
}

/** Saves the corrected details of a case and fetches them again */
export function useUpdateCaseDetails(caseId: number) {
  const queryClient = useQueryClient();

  return useMutation({
    mutationFn: (details: UpdateCaseDetails) =>
      casesApi.updateDetails(caseId, details),
    onSuccess: () =>
      queryClient.invalidateQueries({
        queryKey: ["cases", caseId, "details"],
      }),
  });
}
