export type Role = "ADMIN" | "AGENT" | "EMPLOYEE";
export type TicketStatus = "OPEN" | "IN_PROGRESS" | "WAITING" | "RESOLVED" | "CLOSED";
export type TicketPriority = "LOW" | "MEDIUM" | "HIGH" | "URGENT";
export type TicketCategory = "ACCOUNT" | "HARDWARE" | "SOFTWARE" | "NETWORK" | "ACCESS" | "OTHER";

export interface User {
  id: number;
  email: string;
  fullName: string;
  role: Role;
  active: boolean;
  organizationId: number;
  organizationName: string;
  createdAt: string;
}

export interface TicketSummary {
  id: number;
  ticketNumber: string;
  subject: string;
  category: TicketCategory;
  priority: TicketPriority;
  status: TicketStatus;
  createdByName: string;
  assignedToName: string | null;
  createdAt: string;
  updatedAt: string;
}

export interface CommentItem {
  id: number;
  body: string;
  userId: number;
  userName: string;
  userRole: string;
  createdAt: string;
}

export interface HistoryItem {
  id: number;
  action: string;
  details: string;
  actorName: string;
  createdAt: string;
}

export interface TicketDetail extends TicketSummary {
  description: string;
  createdBy: User;
  assignedTo: User | null;
  aiSummary: string | null;
  resolvedAt: string | null;
  comments: CommentItem[];
  history: HistoryItem[];
}

export interface PageResponse<T> {
  content: T[];
  page: number;
  size: number;
  totalElements: number;
  totalPages: number;
}

export interface DashboardData {
  totalTickets: number;
  openTickets: number;
  inProgressTickets: number;
  resolvedToday: number;
  urgentOpen: number;
  statusBreakdown: Record<string, number>;
  priorityBreakdown: Record<string, number>;
  recentTickets: TicketSummary[];
  attentionTickets: TicketSummary[];
  workload: { agentId: number; agentName: string; openTickets: number }[];
}

export interface KnowledgeArticle {
  id: number;
  title: string;
  content: string;
  category: string | null;
  createdByName: string | null;
  createdAt: string;
  updatedAt: string;
}

export interface AiResult {
  summary: string | null;
  suggestion: string | null;
  similarTickets: {
    id: number | null;
    ticketNumber: string | null;
    subject: string;
    resolution: string;
    score: number;
  }[];
  sources: { title: string; excerpt: string; type: string }[];
  usedFallback: boolean;
}
