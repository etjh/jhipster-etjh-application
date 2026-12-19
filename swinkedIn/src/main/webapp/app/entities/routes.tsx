import React from 'react';
import { Route } from 'react-router';

import { ReducersMapObject, combineReducers } from '@reduxjs/toolkit';
import { useStore } from 'react-redux';

import type { InjectableStore } from 'app/config/store';
import ErrorBoundaryRoutes from 'app/shared/error/error-boundary-routes';
import PageNotFound from 'app/shared/error/page-not-found';

import ContactMoment from './contact-moment';
import Domain from './domain';
import Expert from './expert';
import entitiesReducers from './reducers';
import SwinkedInContact from './swinked-in-contact';
/* jhipster-needle-add-route-import - JHipster will add routes here */

export default () => {
  // Use the store provided by the host application, microfrontends must not rely on module singletons.
  const store = useStore() as InjectableStore;
  store.injectReducer('swinkedin', combineReducers(entitiesReducers as ReducersMapObject));
  return (
    <div>
      <ErrorBoundaryRoutes>
        {/* prettier-ignore */}
        <Route path="/swinked-in-contact/*" element={<SwinkedInContact />} />
        <Route path="/contact-moment/*" element={<ContactMoment />} />
        <Route path="/expert/*" element={<Expert />} />
        <Route path="/domain/*" element={<Domain />} />
        {/* jhipster-needle-add-route-path - JHipster will add routes here */}
        <Route path="*" element={<PageNotFound />} />
      </ErrorBoundaryRoutes>
    </div>
  );
};
