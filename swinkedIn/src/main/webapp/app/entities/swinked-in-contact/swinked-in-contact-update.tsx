import React, { useEffect } from 'react';
import { Button, Col, Row } from 'react-bootstrap';
import { Translate, ValidatedField, ValidatedForm, translate } from 'react-jhipster';
import { Link, useNavigate, useParams } from 'react-router';

import { FontAwesomeIcon } from '@fortawesome/react-fontawesome';

import { useAppDispatch, useAppSelector } from 'app/config/store';

import { createEntity, getEntity, reset, updateEntity } from './swinked-in-contact.reducer';

export const SwinkedInContactUpdate = () => {
  const dispatch = useAppDispatch();

  const navigate = useNavigate();

  const { id } = useParams<'id'>();
  const isNew = id === undefined;

  const swinkedInContactEntity = useAppSelector(state => state.swinkedin.swinkedInContact.entity);
  const loading = useAppSelector(state => state.swinkedin.swinkedInContact.loading);
  const updating = useAppSelector(state => state.swinkedin.swinkedInContact.updating);
  const updateSuccess = useAppSelector(state => state.swinkedin.swinkedInContact.updateSuccess);

  const handleClose = () => {
    navigate('/swinked-in-contact');
  };

  useEffect(() => {
    if (isNew) {
      dispatch(reset());
    } else {
      dispatch(getEntity(id));
    }
  }, []);

  useEffect(() => {
    if (updateSuccess) {
      handleClose();
    }
  }, [updateSuccess]);

  const saveEntity = values => {
    if (values.id !== undefined && typeof values.id !== 'number') {
      values.id = Number(values.id);
    }

    const entity = {
      ...swinkedInContactEntity,
      ...values,
    };

    if (isNew) {
      dispatch(createEntity(entity));
    } else {
      dispatch(updateEntity(entity));
    }
  };

  const defaultValues = () =>
    isNew
      ? {}
      : {
          ...swinkedInContactEntity,
        };

  return (
    <div>
      <Row className="justify-content-center">
        <Col md="8">
          <h2 id="swinkedInApp.swinkedInContact.home.createOrEditLabel" data-cy="SwinkedInContactCreateUpdateHeading">
            <Translate contentKey="swinkedInApp.swinkedInContact.home.createOrEditLabel">Create or edit a SwinkedInContact</Translate>
          </h2>
        </Col>
      </Row>
      <Row className="justify-content-center">
        <Col md="8">
          {loading ? (
            <p>Loading...</p>
          ) : (
            <ValidatedForm mode="all" defaultValues={defaultValues()} onSubmit={saveEntity}>
              {!isNew && (
                <ValidatedField
                  name="id"
                  required
                  readOnly
                  id="swinked-in-contact-id"
                  label={translate('global.field.id')}
                  validate={{ required: true }}
                />
              )}
              <ValidatedField
                label={translate('swinkedInApp.swinkedInContact.name')}
                id="swinked-in-contact-name"
                name="name"
                data-cy="name"
                type="text"
              />
              <ValidatedField
                label={translate('swinkedInApp.swinkedInContact.email')}
                id="swinked-in-contact-email"
                name="email"
                data-cy="email"
                type="text"
              />
              <Button as={Link as any} id="cancel-save" data-cy="entityCreateCancelButton" to="/swinked-in-contact" replace variant="info">
                <FontAwesomeIcon icon="arrow-left" />
                &nbsp;
                <span className="d-none d-md-inline">
                  <Translate contentKey="entity.action.back">Back</Translate>
                </span>
              </Button>
              &nbsp;
              <Button variant="primary" id="save-entity" data-cy="entityCreateSaveButton" type="submit" disabled={updating}>
                <FontAwesomeIcon icon="save" />
                &nbsp;
                <Translate contentKey="entity.action.save">Save</Translate>
              </Button>
            </ValidatedForm>
          )}
        </Col>
      </Row>
    </div>
  );
};

export default SwinkedInContactUpdate;
