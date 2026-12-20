import { useMutation, useQuery, useQueryClient } from "@tanstack/react-query";
import { casesApi } from "../api/cases";
import type { SendMailRequest } from "../api/cases";

export function useMails(caseId: number) {
  const { data, isLoading, error } = useQuery({
    queryKey: ["cases", caseId, "mails"],
    queryFn: () => casesApi.getMails(caseId),
    enabled: Number.isFinite(caseId),
    staleTime: 60_000,
  });

  return { mails: data ?? [], loading: isLoading, error };
}

export function useSendMail(caseId: number) {
  const queryClient = useQueryClient();

  return useMutation({
    mutationFn: (mail: SendMailRequest) => casesApi.sendMail(caseId, mail),
    onSuccess: () =>
      queryClient.invalidateQueries({ queryKey: ["cases", caseId, "mails"] }),
  });
}
