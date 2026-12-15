import { Component } from '@angular/core';

@Component({
  selector: 'app-not-authorized',
  standalone: true,
  template: `<div class="container mt-3"><div class="alert alert-danger">You are not allowed to open this page.</div></div>`
})
export class NotAuthorizedComponent {}
