import { Client } from "@stomp/stompjs";
import { useEffect } from "react";

export function useTicketLiveUpdates(organizationId: number | undefined, onEvent: () => void) {
  useEffect(() => {
    if (!organizationId) return;
    const protocol = window.location.protocol === "https:" ? "wss" : "ws";
    const client = new Client({
      brokerURL: `${protocol}://${window.location.host}/ws`,
      reconnectDelay: 4000,
      heartbeatIncoming: 10000,
      heartbeatOutgoing: 10000,
      onConnect: () => {
        client.subscribe(`/topic/org/${organizationId}/tickets`, () => onEvent());
      },
    });
    client.activate();
    return () => {
      void client.deactivate();
    };
  }, [organizationId, onEvent]);
}
