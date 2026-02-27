export type FileResult = {
	code : number,
	path ?: string
}

export type FileCallback = (data : FileResult) => void

export declare function pickerFile(type : string, callback : FileCallback) : void