// In-memory seed data for the companion backend (a prop for the mobile app).
export interface User {
  id: string;
  email: string;
  password: string;
  name: string;
  orgName: string;
}

export interface Invoice {
  id: string;
  userId: string;
  number: string;
  customer: string;
  status: 'draft' | 'sent' | 'paid' | 'overdue';
  total: string;
  currency: string;
  dueDate: string;
}

export interface Expense {
  id: string;
  userId: string;
  merchant: string;
  category: string;
  amount: string;
  currency: string;
  status: 'pending' | 'approved' | 'rejected';
  date: string;
}

export interface Notification {
  id: string;
  userId: string;
  title: string;
  body: string;
  read: boolean;
  createdAt: string;
}

export const users: User[] = [
  { id: 'u1', email: 'demo@ledgerly.example', password: 'Password123!', name: 'Demo User', orgName: 'Acme Inc' },
  { id: 'u2', email: 'alex@ledgerly.example', password: 'Password123!', name: 'Alex Rivera', orgName: 'Acme Inc' },
];

export const invoices: Invoice[] = [
  { id: 'inv1', userId: 'u1', number: 'INV-00001', customer: 'Globex', status: 'paid', total: '1240.00', currency: 'USD', dueDate: '2026-11-20' },
  { id: 'inv2', userId: 'u1', number: 'INV-00002', customer: 'Initech', status: 'sent', total: '860.50', currency: 'USD', dueDate: '2026-12-15' },
  { id: 'inv3', userId: 'u1', number: 'INV-00003', customer: 'Umbrella', status: 'overdue', total: '3120.00', currency: 'USD', dueDate: '2026-11-05' },
  { id: 'inv4', userId: 'u2', number: 'INV-00004', customer: 'Soylent', status: 'draft', total: '540.00', currency: 'USD', dueDate: '2026-12-28' },
];

export const expenses: Expense[] = [
  { id: 'exp1', userId: 'u1', merchant: 'CloudHost', category: 'Software', amount: '89.00', currency: 'USD', status: 'approved', date: '2026-11-10' },
  { id: 'exp2', userId: 'u1', merchant: 'Taxi Co', category: 'Travel', amount: '24.50', currency: 'USD', status: 'pending', date: '2026-11-18' },
];

export const notifications: Notification[] = [
  { id: 'n1', userId: 'u1', title: 'Invoice paid', body: 'INV-00001 was paid by Globex.', read: false, createdAt: '2026-11-20T09:12:00Z' },
  { id: 'n2', userId: 'u1', title: 'Invoice overdue', body: 'INV-00003 is overdue.', read: false, createdAt: '2026-11-06T08:00:00Z' },
];
