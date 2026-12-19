import React from 'react';
import { Route } from 'react-router';

import ErrorBoundaryRoutes from 'app/shared/error/error-boundary-routes';

import SwinkedInContact from './swinked-in-contact';
import SwinkedInContactDeleteDialog from './swinked-in-contact-delete-dialog';
import SwinkedInContactDetail from './swinked-in-contact-detail';
import SwinkedInContactUpdate from './swinked-in-contact-update';

const SwinkedInContactRoutes = () => (
  <ErrorBoundaryRoutes>
    <Route index element={<SwinkedInContact />} />
    <Route path="new" element={<SwinkedInContactUpdate />} />
    <Route path=":id">
      <Route index element={<SwinkedInContactDetail />} />
      <Route path="edit" element={<SwinkedInContactUpdate />} />
      <Route path="delete" element={<SwinkedInContactDeleteDialog />} />
    </Route>
  </ErrorBoundaryRoutes>
);

export default SwinkedInContactRoutes;
