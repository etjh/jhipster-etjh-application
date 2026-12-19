import React, { useEffect } from 'react';
import { Button, Col, Row } from 'react-bootstrap';
import { Translate } from 'react-jhipster';
import { Link, useParams } from 'react-router';

import { FontAwesomeIcon } from '@fortawesome/react-fontawesome';

import { useAppDispatch, useAppSelector } from 'app/config/store';

import { getEntity } from './swinked-in-contact.reducer';

export const SwinkedInContactDetail = () => {
  const dispatch = useAppDispatch();

  const { id } = useParams<'id'>();

  useEffect(() => {
    dispatch(getEntity(id!));
  }, []);

  const swinkedInContactEntity = useAppSelector(state => state.swinkedin.swinkedInContact.entity);
  return (
    <Row>
      <Col md="8">
        <h2 data-cy="swinkedInContactDetailsHeading">
          <Translate contentKey="swinkedInApp.swinkedInContact.detail.title">SwinkedInContact</Translate>
        </h2>
        <dl className="jh-entity-details">
          <dt>
            <span id="id">
              <Translate contentKey="global.field.id">ID</Translate>
            </span>
          </dt>
          <dd>{swinkedInContactEntity.id}</dd>
          <dt>
            <span id="name">
              <Translate contentKey="swinkedInApp.swinkedInContact.name">Name</Translate>
            </span>
          </dt>
          <dd>{swinkedInContactEntity.name}</dd>
          <dt>
            <span id="email">
              <Translate contentKey="swinkedInApp.swinkedInContact.email">Email</Translate>
            </span>
          </dt>
          <dd>{swinkedInContactEntity.email}</dd>
        </dl>
        <Button as={Link as any} to="/swinked-in-contact" replace variant="info" data-cy="entityDetailsBackButton">
          <FontAwesomeIcon icon="arrow-left" />{' '}
          <span className="d-none d-md-inline">
            <Translate contentKey="entity.action.back">Back</Translate>
          </span>
        </Button>
        &nbsp;
        <Button as={Link as any} to={`/swinked-in-contact/${swinkedInContactEntity.id}/edit`} replace variant="primary">
          <FontAwesomeIcon icon="pencil-alt" />{' '}
          <span className="d-none d-md-inline">
            <Translate contentKey="entity.action.edit">Edit</Translate>
          </span>
        </Button>
      </Col>
    </Row>
  );
};

export default SwinkedInContactDetail;
