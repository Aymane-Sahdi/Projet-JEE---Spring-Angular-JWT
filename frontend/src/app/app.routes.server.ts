import { RenderMode, ServerRoute } from '@angular/ssr';

// Pages depend on the signed-in user (token kept in the browser), so they are rendered client-side.
export const serverRoutes: ServerRoute[] = [
  {
    path: '**',
    renderMode: RenderMode.Client
  }
];
