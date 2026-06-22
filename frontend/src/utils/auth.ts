export interface UserInfo {
  account: string
  role: '管理员' | '场长' | '养殖员' | string
  boxId?: string
}

export const getUser = (): UserInfo => {
  try {
    const s = localStorage.getItem('user')
    return s ? JSON.parse(s) : { account: '', role: '' }
  } catch {
    return { account: '', role: '' }
  }
}

export const isAdmin  = () => ['管理员', '场长'].includes(getUser().role)
export const isFarmer = () => getUser().role === '养殖员'
export const myBoxId  = () => getUser().boxId ?? ''
