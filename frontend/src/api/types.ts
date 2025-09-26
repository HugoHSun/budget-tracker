export type ID = number;

export interface UserRes {
  id: ID;
  email: string;
  firstName: string;
  lastName: string;
  name: string;
  roles: string[];
}

export interface RegisterReq {
  email: string;
  firstName: string;  // 1..60
  lastName: string;   // 1..60
  password: string;   // 6..100
}

export interface RegisterRes {
  user: UserRes;
}

export interface LoginReq {
  email: string;
  password: string;
}

export interface LoginRes {
  accessToken: string;
  user: UserRes;
}

export interface RefreshRes {
  accessToken: string;
}

export interface ErrorRes {
  error: string;
  message: string;
}

export interface CategoryCreateReq {
  name: string;
  icon?: string;
}

export interface CategoryRes {
  id: ID;
  name: string;
  icon: string;
  preset: boolean;
}
