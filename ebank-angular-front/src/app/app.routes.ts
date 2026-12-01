import { Routes } from '@angular/router';
import { Accounts } from './accounts/accounts';
import { Customers } from './customers/customers';
import { Chat } from './chat/chat';

export const routes: Routes = [
  { path: 'accounts', component: Accounts },
  { path: 'customers', component: Customers },
  { path: 'chat', component: Chat },
  { path: '', redirectTo: 'accounts', pathMatch: 'full' }
];
