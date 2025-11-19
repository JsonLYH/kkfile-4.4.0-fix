package cn.keking.service.impl;

import cn.keking.config.ConfigConstants;
import cn.keking.model.FileAttribute;
import cn.keking.model.ReturnResponse;
import cn.keking.service.FileHandlerService;
import cn.keking.service.FilePreview;
import cn.keking.utils.DownloadUtils;
import cn.keking.utils.EncodingDetects;
import cn.keking.utils.KkFileUtils;
import jodd.util.StringUtil;
import org.apache.commons.codec.binary.Base64;
import org.springframework.stereotype.Service;
import org.springframework.ui.Model;
import org.springframework.web.util.HtmlUtils;

import java.io.*;
import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;
import java.nio.file.Path;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Created by kl on 2018/1/17.
 * Content :处理文本文件
 */
@Service
public class SimTextFilePreviewImpl implements FilePreview {

    private final FileHandlerService fileHandlerService;
    private final OtherFilePreviewImpl otherFilePreview;

    public SimTextFilePreviewImpl(FileHandlerService fileHandlerService,OtherFilePreviewImpl otherFilePreview) {
        this.fileHandlerService = fileHandlerService;
        this.otherFilePreview = otherFilePreview;
    }

    @Override
    public String filePreviewHandle(String url, Model model, FileAttribute fileAttribute) {
        String fileName = fileAttribute.getName();
        boolean forceUpdatedCache=fileAttribute.forceUpdatedCache();
        String filePath = fileAttribute.getOriginFilePath();
        System.out.println("originFilePath:"+filePath);
        String decodeRealFileUrl = URLDecoder.decode(fileAttribute.getUrl());
        //在压缩包预览文本时，真实的路径
        String realFilePath = KkFileUtils.extractKkCompressfilepath(decodeRealFileUrl, "kkCompressfilepath");
        if(StringUtil.isNotBlank(realFilePath)){
            //重写拼接filePath
            String osName = System.getProperty("os.name").toLowerCase();
            //运行在非Linux系统
            if(!osName.contains("linux")){
                realFilePath = realFilePath.replace("/","\\");
            }
            //Linux系统是/，window是\
            String[] filePaths = filePath.split(Pattern.quote( osName.contains("linux") ? "/":"\\"));
            filePaths[filePaths.length - 1] = realFilePath;
            filePath = StringUtil.join(filePaths, osName.contains("linux") ? "/":"\\");
            System.out.println("filePath:"+filePath);
        }
        //首次未缓存，则先下载，再缓存，如果是压缩文件则直接返回本地文件，不会请求网络io下载
        if (forceUpdatedCache || !fileHandlerService.listConvertedFiles().containsKey(fileName) || !ConfigConstants.isCacheEnabled()) {
            ReturnResponse<String> response = DownloadUtils.downLoad(fileAttribute, fileName);
            if (response.isFailure()) {
                return otherFilePreview.notSupportedFile(model, fileAttribute, response.getMsg());
            }
            filePath = response.getContent();
            if (ConfigConstants.isCacheEnabled()) {
                //内存缓存
                fileHandlerService.addConvertedFile(fileName, filePath);  //加入缓存
            }
            try {
                String  fileData = HtmlUtils.htmlEscape(textData(filePath,fileName));
                model.addAttribute("textData", Base64.encodeBase64String(fileData.getBytes()));
            } catch (IOException e) {
                return otherFilePreview.notSupportedFile(model, fileAttribute, e.getLocalizedMessage());
            }
            return TXT_FILE_PREVIEW_PAGE;
        }
        String  fileData = null;
        try {
            fileData = HtmlUtils.htmlEscape(textData(filePath,fileName));
        } catch (IOException e) {
            e.printStackTrace();
        }
        model.addAttribute("textData", Base64.encodeBase64String(fileData.getBytes()));
        return TXT_FILE_PREVIEW_PAGE;
    }

    private String textData(String filePath,String fileName) throws IOException {
        File file = new File(filePath);
        if (KkFileUtils.isIllegalFileName(fileName)) {
            return null;
        }
        if (!file.exists() || file.length() == 0) {
            return "";
        } else {
            String charset = EncodingDetects.getJavaEncode(filePath);
            if ("ASCII".equals(charset)) {
                charset = StandardCharsets.US_ASCII.name();
            }
            BufferedReader br = new BufferedReader(new InputStreamReader(new FileInputStream(filePath), charset));
            StringBuilder result = new StringBuilder();
            String line;
            while ((line = br.readLine()) != null) {
                result.append(line).append("\r\n");
            }
            br.close();
            return result.toString();
        }
    }
}
