import { useMutation, useQueryClient } from "@tanstack/react-query";
import { casesApi } from "../api/cases";
import type { UpdateCaseStatus } from "../api/cases";

export function useUpdateCaseStatus(id: number) {
  const queryClient = useQueryClient();

  return useMutation({
    mutationFn: (body: UpdateCaseStatus) => casesApi.updateStatus(id, body),
    onSuccess: () => {
      queryClient.invalidateQueries();
    },
  });
}
