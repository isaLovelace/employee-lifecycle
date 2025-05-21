import {bootstrapApplication} from '@angular/platform-browser';
import {AppComponent} from './app/app.component';
import {importProvidersFrom} from "@angular/core";
import {HttpClientModule} from "@angular/common/http";

import {routes} from "./app/app.routes";
import {provideRouter} from "@angular/router";

bootstrapApplication(AppComponent, {
    providers: [
        importProvidersFrom(HttpClientModule),
        provideRouter(routes) // even tho is deprecated is still the best practice for today - angular 18 should use another approach
    ]
});
