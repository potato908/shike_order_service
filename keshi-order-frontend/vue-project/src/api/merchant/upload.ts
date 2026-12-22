import request from "@/utils/request";

export interface ImageUploadVO {
  url: string;
}

// 上传图片（店铺头像、菜品图片共用），返回图片访问 URL
export const uploadImageApi = (file: File) => {
  const formData = new FormData();
  formData.append("file", file);
  return request.post<ImageUploadVO>("/merchant/files/upload", formData);
};
