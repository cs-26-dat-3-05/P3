import { useQuery } from "@tanstack/react-query";
import { organizerApi } from "../api/organizer";

/** Fetches an organizer from Place2Book, unless the id is missing */
export function useOrganizer(organizerId: string | null | undefined) {
  // Number(null) is 0, so a missing id has to be handled first
  const id = organizerId ? Number(organizerId) : NaN;

  const { data, isLoading, error } = useQuery({
    queryKey: ["organizers", id],
    queryFn: () => organizerApi.getById(id),
    enabled: Number.isFinite(id),
    staleTime: 5 * 60_000,
  });

  return { organizer: data ?? null, loading: isLoading, error };
}
