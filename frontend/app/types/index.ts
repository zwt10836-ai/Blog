export interface ApiResponse<T> {
  code: number
  message: string
  data: T
}

export interface PageResult<T> {
  records: T[]
  total: number
  page: number
  size: number
}

export interface ArticleListItem {
  id: number
  slug: string
  title: string
  summary: string
  coverImage: string | null
  authorName: string | null
  authorId: number
  categoryName: string | null
  tags: string[]
  readingMinutes: number
  viewCount: number
  pinned: boolean
  publishedAt: string | null
}

export interface ArticleDetail extends ArticleListItem {
  contentHtml: string
  authorBio: string | null
  categoryId: number | null
  wordCount: number
  updatedAt: string
}

export interface LoginUser {
  id: number
  username: string
  nickname: string
  roles: string[]
}

export interface LoginResponse {
  accessToken: string
  expiresIn: number
  user: LoginUser
}
