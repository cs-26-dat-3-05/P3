import { useMutation, useQueryClient } from "@tanstack/react-query";
import { casesApi } from "../api/cases";
import type { UpdateCaseStatus } from "../api/cases";

/** Changes the status of a case */
export function useUpdateCaseStatus(id: number) {
  const queryClient = useQueryClient();

  return useMutation({
    mutationFn: (body: UpdateCaseStatus) => casesApi.updateStatus(id, body),
    onSuccess: () => {
      // the status is used in many places, so everything is fetched again
      queryClient.invalidateQueries();
    },
  });
}
