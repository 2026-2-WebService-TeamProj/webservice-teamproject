import React from 'react'
import { Link, useNavigate, useMatch } from 'react-router-dom'
import { Formik, Form, Field } from 'formik'
import { FormErrors } from '../components'
import { useAuth } from '../hooks'
import api, { errorMessage } from '../api'

function Auth() {
  const navigate = useNavigate()
  const isRegister = useMatch('/register')
  const { login } = useAuth()

  async function onSubmit(values, actions) {
    try {
      const credentials = { email: values.email, password: values.password }
      let data

      if (isRegister) {
        await api.post('/users', { ...credentials, nickname: values.username })
        const loginResponse = await api.post('/auth/login', credentials)
        data = loginResponse.data
      } else {
        const loginResponse = await api.post('/auth/login', credentials)
        data = loginResponse.data
      }

      login(data)

      navigate('/')
    } catch (error) {
      actions.setStatus(errorMessage(error, '회원가입 또는 로그인에 실패했습니다.'))
    }
  }

  const loginInitialValues = { email: '', password: '' }

  return (
    <div className="auth-page">
      <div className="container page">
        <div className="row">
          <div className="col-md-6 offset-md-3 col-xs-12">
            <h1 className="text-xs-center">Sign {isRegister ? 'up' : 'in'}</h1>
            <p className="text-xs-center">
              <Link to="/register">{isRegister ? 'Have' : 'Need'} an account?</Link>
            </p>
            <Formik
              onSubmit={onSubmit}
              initialValues={isRegister ? { ...loginInitialValues, username: '' } : loginInitialValues}
            >
              {({ isSubmitting, status }) => (
                <>
                  {status && <p className="error-messages">{status}</p>}
                  <FormErrors />
                  <Form>
                    {isRegister && (
                      <fieldset className="form-group">
                        <Field
                          type="text"
                          name="username"
                          className="form-control form-control-lg"
                          placeholder="Your Name"
                        />
                      </fieldset>
                    )}
                    <fieldset className="form-group">
                      <Field type="email" name="email" className="form-control form-control-lg" placeholder="Email" />
                    </fieldset>
                    <fieldset className="form-group">
                      <Field
                        type="password"
                        name="password"
                        className="form-control form-control-lg"
                        placeholder="Password"
                      />
                    </fieldset>
                    <button disabled={isSubmitting} type="submit" className="btn btn-lg btn-primary pull-xs-right">
                      Sign {isRegister ? 'up' : 'in'}
                    </button>
                  </Form>
                </>
              )}
            </Formik>
          </div>
        </div>
      </div>
    </div>
  )
}

export default Auth
