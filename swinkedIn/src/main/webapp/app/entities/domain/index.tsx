import React from 'react';
import { Route } from 'react-router';

import ErrorBoundaryRoutes from 'app/shared/error/error-boundary-routes';

import Domain from './domain';
import DomainDeleteDialog from './domain-delete-dialog';
import DomainDetail from './domain-detail';
import DomainUpdate from './domain-update';

const DomainRoutes = () => (
  <ErrorBoundaryRoutes>
    <Route index element={<Domain />} />
    <Route path="new" element={<DomainUpdate />} />
    <Route path=":id">
      <Route index element={<DomainDetail />} />
      <Route path="edit" element={<DomainUpdate />} />
      <Route path="delete" element={<DomainDeleteDialog />} />
    </Route>
  </ErrorBoundaryRoutes>
);

export default DomainRoutes;
