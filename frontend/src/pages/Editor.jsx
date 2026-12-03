import { Form, Formik, Field } from 'formik'
import React from 'react'
import { useNavigate, useParams } from 'react-router-dom'
import { useQueryClient } from 'react-query'
import api, { apiUrl, errorMessage } from '../api'
import { useArticleDetailQuery, useArticleImagesQuery } from '../hooks'

const MAX_FILE_SIZE = 5 * 1024 * 1024 // 백엔드 업로드 제한과 같게 5MB
const IMAGE_TYPES = ['image/jpeg', 'image/png', 'image/gif', 'image/webp']

// 후기 작성·수정 화면
// - 수정: GET /api/articles/{id}로 불러와서 PUT /api/articles/{id}로 저장
// - 작성: POST /api/articles (로그인 연동 전이라 작성자 ID를 직접 입력)
// - 이미지: 저장한 뒤 선택한 파일을 POST /api/articles/{id}/images로 한 장씩 업로드
function Editor() {
  const navigate = useNavigate()
  const queryClient = useQueryClient()
  const { slug: id } = useParams()
  const isEdit = !!id

  const articleQuery = useArticleDetailQuery(id)
  const imagesQuery = useArticleImagesQuery(id)
  const article = articleQuery.data || {}
  const savedImages = imagesQuery.data || []

  const [files, setFiles] = React.useState([]) // { file, preview }
  const [fileError, setFileError] = React.useState('')
  const [submitError, setSubmitError] = React.useState('')

  // 미리보기용 object URL은 화면을 떠날 때 정리한다.
  const filesRef = React.useRef(files)
  filesRef.current = files
  React.useEffect(() => () => filesRef.current.forEach(({ preview }) => URL.revokeObjectURL(preview)), [])

  function onSelectFiles(event) {
    const selected = Array.from(event.target.files || [])
    const invalid = selected.filter((file) => !IMAGE_TYPES.includes(file.type) || file.size > MAX_FILE_SIZE)

    setFileError(invalid.length ? `이미지(jpg, png, gif, webp) 5MB 이하만 올릴 수 있어요: ${invalid.map((f) => f.name).join(', ')}` : '')
    setFiles((prev) => [
      ...prev,
      ...selected.filter((file) => !invalid.includes(file)).map((file) => ({ file, preview: URL.createObjectURL(file) })),
    ])
    event.target.value = '' // 같은 파일을 다시 고를 수 있게 초기화
  }

  function removeSelected(index) {
    setFiles((prev) => {
      URL.revokeObjectURL(prev[index].preview)
      return prev.filter((_, i) => i !== index)
    })
  }

  async function deleteSavedImage(imageId) {
    if (!window.confirm('이 이미지를 삭제할까요?')) return

    try {
      await api.delete(`/images/${imageId}`)
      queryClient.invalidateQueries(['articleImages', String(id)])
    } catch (error) {
      setSubmitError(errorMessage(error, '이미지를 삭제하지 못했습니다.'))
    }
  }

  async function onSubmit(values) {
    setSubmitError('')

    let articleId = id
    try {
      if (isEdit) {
        const { title, body, region } = values
        await api.put(`/articles/${id}`, { title, body, region })
      } else {
        const { data } = await api.post('/articles', { ...values, userId: Number(values.userId) })
        articleId = data.id
      }
    } catch (error) {
      setSubmitError(errorMessage(error, '후기를 저장하지 못했습니다.'))
      return
    }

    // 글이 저장된 뒤 이미지를 한 장씩 업로드 (multipart/form-data, 파트 이름 file)
    for (const { file } of files) {
      const formData = new FormData()
      formData.append('file', file)
      try {
        await api.post(`/articles/${articleId}/images`, formData)
      } catch (error) {
        setSubmitError(`후기는 저장했지만 ${file.name} 업로드에 실패했어요: ${errorMessage(error)}`)
        queryClient.invalidateQueries(['articleImages', String(articleId)])
        return
      }
    }

    queryClient.invalidateQueries(['article', String(articleId)])
    queryClient.invalidateQueries(['articleImages', String(articleId)])
    queryClient.invalidateQueries('/articles')
    navigate(`/article/${articleId}`)
  }

  if (isEdit && articleQuery.isError) {
    return (
      <div className="container page">
        <ul className="error-messages">
          <li>{errorMessage(articleQuery.error, '후기를 불러오지 못했습니다.')}</li>
        </ul>
      </div>
    )
  }

  return (
    <div className="editor-page">
      <div className="container page">
        <div className="row">
          <div className="col-md-10 offset-md-1 col-xs-12">
            <Formik
              onSubmit={onSubmit}
              initialValues={{
                title: article.title || '',
                region: article.region || '',
                body: article.body || '',
                userId: '',
              }}
              enableReinitialize
            >
              {({ isSubmitting }) => (
                <>
                  {submitError && (
                    <ul className="error-messages">
                      <li>{submitError}</li>
                    </ul>
                  )}
                  <Form>
                    <fieldset disabled={isSubmitting}>
                      <fieldset className="form-group">
                        <Field name="title" type="text" className="form-control form-control-lg" placeholder="후기 제목" />
                      </fieldset>
                      <fieldset className="form-group">
                        <Field name="region" type="text" className="form-control" placeholder="여행 지역 (예: 제주, 부산)" />
                      </fieldset>
                      <fieldset className="form-group">
                        <Field name="body" as="textarea" className="form-control" rows={8} placeholder="여행 후기를 적어 주세요" />
                      </fieldset>
                      {!isEdit && (
                        <fieldset className="form-group">
                          {/* 로그인 연동 전 임시 입력칸: 로그인이 붙으면 로그인한 사용자로 대체 */}
                          <Field name="userId" type="number" min="1" className="form-control" placeholder="작성자 ID (로그인 연동 전 임시)" />
                        </fieldset>
                      )}

                      <fieldset className="form-group">
                        <label htmlFor="article-images" className="image-upload-label">
                          <i className="ion-image" /> 사진 첨부 (jpg, png, gif, webp · 장당 5MB 이하 · 여러 장 가능)
                        </label>
                        <input
                          id="article-images"
                          type="file"
                          accept={IMAGE_TYPES.join(',')}
                          multiple
                          className="form-control"
                          onChange={onSelectFiles}
                        />
                        {fileError && <p className="text-danger image-upload-error">{fileError}</p>}

                        {(savedImages.length > 0 || files.length > 0) && (
                          <div className="image-upload-preview">
                            {savedImages.map((image) => (
                              <div key={`saved-${image.id}`} className="image-upload-item">
                                <img src={apiUrl(image.url)} alt={image.originalName} />
                                <button type="button" className="btn btn-sm btn-outline-danger" onClick={() => deleteSavedImage(image.id)}>
                                  삭제
                                </button>
                              </div>
                            ))}
                            {files.map(({ file, preview }, index) => (
                              <div key={preview} className="image-upload-item is-new">
                                <img src={preview} alt={file.name} />
                                <button type="button" className="btn btn-sm btn-outline-secondary" onClick={() => removeSelected(index)}>
                                  빼기
                                </button>
                              </div>
                            ))}
                          </div>
                        )}
                      </fieldset>

                      <button className="btn btn-lg pull-xs-right btn-primary" type="submit">
                        {isEdit ? '수정 완료' : '후기 등록'}
                      </button>
                    </fieldset>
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

export default Editor
