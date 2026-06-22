<template>
  <div class="course-detail-page">
    <!-- 顶部导航栏 -->
    <div class="detail-header">
      <el-button icon="el-icon-arrow-left" @click="goBack">返回</el-button>
      <span class="header-title">{{ courseInfo.courseName || '课程详情' }}</span>
    </div>

    <!-- Tab 标签 -->
    <el-tabs v-model="activeTab" class="detail-tabs" @tab-click="onTabClick">
      <!-- 任务 Tab（签到） -->
      <el-tab-pane label="任务" name="task">
        <div class="tab-content">
          <div class="tab-toolbar">
            <el-button type="primary" size="small" icon="el-icon-plus" @click="openCheckinDialog">发布签到</el-button>
          </div>
          <el-table :data="checkinList" v-loading="checkinLoading" border size="small" v-if="checkinList.length > 0">
            <el-table-column prop="title" label="签到标题"></el-table-column>
            <el-table-column prop="checkin_type" label="签到方式" width="150">
              <template slot-scope="scope">
                {{ checkinTypeLabel[scope.row.checkin_type] || scope.row.checkin_type }}
              </template>
            </el-table-column>
            <el-table-column prop="status" label="状态" width="80">
              <template slot-scope="scope">
                <el-tag :type="!scope.row.is_ended ? 'success' : 'info'" size="small">
                  {{ !scope.row.is_ended ? '进行中' : '已结束' }}
                </el-tag>
              </template>
            </el-table-column>
            <el-table-column label="剩余时间" width="120">
              <template slot-scope="scope">
                <template v-if="scope.row.end_time">
                  <span v-if="!scope.row.is_ended" style="color: #67C23A;">
                    {{ getRemainingTime(scope.row.end_time) }}
                  </span>
                  <span v-else style="color: #909399;">已结束</span>
                </template>
                <span v-else style="color: #909399;">不限时</span>
              </template>
            </el-table-column>
            <el-table-column prop="created_at" label="发布时间" width="160"></el-table-column>
            <el-table-column label="操作" width="240">
              <template slot-scope="scope">
                <el-button type="text" size="small" @click="showCheckinRecords(scope.row)">查看结果</el-button>
                <el-button v-if="scope.row.checkin_type === 'gesture' && scope.row.gesture_pattern"
                  type="text" size="small" @click="showGesturePattern(scope.row)">手势</el-button>
                <el-button v-if="scope.row.checkin_type === 'qrcode' && !scope.row.is_ended"
                  type="text" size="small" @click="showQrcodeDialog(scope.row)">二维码</el-button>
                <el-button v-if="!scope.row.is_ended"
                  type="text" size="small" style="color: #f56c6c;" @click="closeCheckin(scope.row)">关闭</el-button>
              </template>
            </el-table-column>
          </el-table>
          <el-empty v-else description="暂无签到"></el-empty>
        </div>
      </el-tab-pane>

      <!-- 作业 Tab -->
      <el-tab-pane label="作业" name="homework">
        <div class="tab-content">
          <div class="tab-toolbar">
            <el-button type="primary" size="small" icon="el-icon-plus" @click="openHomeworkDialog">发布作业</el-button>
          </div>
          <el-table :data="homeworkList" v-loading="homeworkLoading" border size="small" v-if="homeworkList.length > 0">
            <el-table-column prop="title" label="作业标题"></el-table-column>
            <el-table-column prop="content" label="作业内容" show-overflow-tooltip></el-table-column>
            <el-table-column prop="deadline" label="截止时间" width="180"></el-table-column>
            <el-table-column label="提交情况" width="100">
              <template slot-scope="scope">
                <el-button type="text" size="small" @click="openHomeworkSubmissions(scope.row)">查看提交</el-button>
              </template>
            </el-table-column>
            <el-table-column label="操作" width="120">
              <template slot-scope="scope">
                <el-button type="text" size="small" style="color: #f56c6c;" @click="deleteHomework(scope.row)">删除</el-button>
              </template>
            </el-table-column>
          </el-table>
          <el-empty v-else description="暂无作业"></el-empty>
        </div>
      </el-tab-pane>

      <!-- 考试 Tab -->
      <el-tab-pane label="考试" name="exam">
        <div class="tab-content">
          <div class="tab-toolbar">
            <el-button type="primary" size="small" icon="el-icon-plus" @click="openExamDialog">发布考试</el-button>
          </div>
          <el-table :data="examList" v-loading="examLoading" border size="small" v-if="examList.length > 0">
            <el-table-column prop="title" label="考试标题"></el-table-column>
            <el-table-column prop="content" label="考试说明" show-overflow-tooltip></el-table-column>
            <el-table-column prop="exam_date" label="考试时间" width="180"></el-table-column>
            <el-table-column prop="duration" label="时长(分钟)" width="100"></el-table-column>
            <el-table-column prop="created_at" label="发布时间" width="180"></el-table-column>
            <el-table-column label="成绩管理" width="100">
              <template slot-scope="scope">
                <el-button type="text" size="small" @click="openExamSubmissions(scope.row)">查看结果</el-button>
              </template>
            </el-table-column>
          </el-table>
          <el-empty v-else description="暂无考试"></el-empty>
        </div>
      </el-tab-pane>

      <!-- 讨论 Tab -->
      <el-tab-pane label="讨论" name="discussion">
        <div class="tab-content">
          <div class="tab-toolbar">
            <el-button type="primary" size="small" icon="el-icon-plus" @click="openDiscussionDialog">发布讨论</el-button>
          </div>
          <el-table :data="discussionList" v-loading="discussionLoading" border size="small" v-if="discussionList.length > 0">
            <el-table-column prop="title" label="讨论标题"></el-table-column>
            <el-table-column prop="content" label="讨论内容" show-overflow-tooltip></el-table-column>
            <el-table-column prop="created_at" label="发布时间" width="180"></el-table-column>
            <el-table-column label="参与情况" width="100">
              <template slot-scope="scope">
                <el-button type="text" size="small" @click="openDiscussionDetail(scope.row)">查看详情</el-button>
              </template>
            </el-table-column>
          </el-table>
          <el-empty v-else description="暂无讨论"></el-empty>
        </div>
      </el-tab-pane>

      <!-- 章节 Tab -->
      <el-tab-pane label="章节" name="chapter">
        <div class="tab-content">
          <el-empty description="暂无章节"></el-empty>
        </div>
      </el-tab-pane>

      <!-- 更多 Tab -->
      <el-tab-pane label="更多" name="more">
        <div class="tab-content more-section">
          <h4>课程信息</h4>
          <div class="info-list">
            <div class="info-item"><label>班级</label><span>{{ courseInfo.className || '-' }}</span></div>
            <div class="info-item"><label>学期</label><span>{{ courseInfo.semesterName || '-' }}</span></div>
            <div class="info-item"><label>排课类型</label><span>{{ scheduleTypeLabel }}</span></div>
            <div class="info-item"><label>状态</label><span>{{ statusLabel }}</span></div>
            <div class="info-item"><label>教学周</label><span>{{ courseInfo.weekRange || '-' }}</span></div>
            <div class="info-item"><label>上课时间</label><span>{{ weekLabel }} {{ courseInfo.sectionName || '' }}</span></div>
            <div class="info-item"><label>教室</label><span>{{ courseInfo.roomNumber || '-' }} {{ courseInfo.buildingName || '' }}</span></div>
          </div>

          <el-divider></el-divider>

          <h4>操作</h4>
          <el-button type="primary" plain size="small" @click="openStudentDialog">管理学生</el-button>
        </div>
      </el-tab-pane>
    </el-tabs>

    <!-- 签到发布弹窗 -->
    <el-dialog title="发布签到" :visible.sync="checkinDialogVisible" width="500px" @close="cancelGestureDraw">
      <el-form label-width="90px">
        <el-form-item label="签到方式" required>
          <el-radio-group v-model="checkinForm.checkinType" @change="onCheckinTypeChange">
            <el-radio label="qrcode">二维码签到</el-radio>
            <el-radio label="photo">拍照签到</el-radio>
            <el-radio label="gesture">手势签到</el-radio>
            <el-radio label="code">四位数签到码</el-radio>
          </el-radio-group>
        </el-form-item>
        <el-form-item label="签到标题" required>
          <el-input v-model="checkinForm.title" placeholder="请输入签到标题"></el-input>
        </el-form-item>
        <el-form-item label="签到时长">
          <el-input-number v-model="checkinForm.durationMinutes" :min="0" :max="1440"
            placeholder="分钟" style="width: 100%;"></el-input-number>
          <span style="color: #909399; font-size: 12px;">设置多少分钟后自动结束签到，0 或不填表示不限时</span>
        </el-form-item>
        <el-form-item label="允许补签">
          <el-switch v-model="checkinForm.allowMakeup" :active-value="1" :inactive-value="0"></el-switch>
          <span style="color: #909399; font-size: 12px; margin-left: 10px;">
            开启后，学生可在签到结束后补签，签到状态记为"迟到"
          </span>
        </el-form-item>
        <!-- 手势签到：9宫格绘制 -->
        <el-form-item v-if="checkinForm.checkinType === 'gesture'" label="设定手势">
          <div class="gesture-grid" @mousedown.prevent="startGesture" @mousemove.prevent="moveGesture" @mouseup="endGesture" @mouseleave="endGesture">
            <svg class="gesture-svg" width="200" height="200">
              <line v-for="(line, i) in gestureLines" :key="'l'+i"
                :x1="line.x1" :y1="line.y1" :x2="line.x2" :y2="line.y2"
                stroke="#409EFF" stroke-width="4" stroke-linecap="round"/>
              <circle v-for="(dot, i) in gestureDots" :key="'d'+i"
                :cx="dot.cx" :cy="dot.cy" r="16"
                :fill="dot.active ? '#409EFF' : '#E4E7ED'"
                :stroke="dot.active ? '#337ECC' : '#C0C4CC'" stroke-width="2"/>
              <text v-for="(dot, i) in gestureDots" :key="'t'+i"
                :x="dot.cx" :y="dot.cy + 5" text-anchor="middle" font-size="12"
                :fill="dot.active ? '#fff' : '#909399'">{{ i + 1 }}</text>
            </svg>
          </div>
          <div style="color: #909399; font-size: 12px; margin-top: 4px;">
            当前手势: {{ checkinForm.gesturePattern || '请依次点击圆点画出图案' }}
          </div>
          <el-button size="small" @click="resetGesture" v-if="checkinForm.gesturePattern">重置</el-button>
        </el-form-item>
      </el-form>
      <div slot="footer">
        <el-button @click="checkinDialogVisible = false; cancelGestureDraw()">取消</el-button>
        <el-button type="primary" @click="submitCheckin">发布</el-button>
      </div>
    </el-dialog>

    <!-- 签到结果弹窗 -->
    <el-dialog title="签到结果" :visible.sync="recordsDialogVisible" width="900px">
      <div v-if="currentCheckin">
        <div class="records-info">
          <span>签到方式: {{ checkinTypeLabel[currentCheckin.checkin_type] || currentCheckin.checkin_type }}</span>
          <span v-if="currentCheckin.checkin_code">签到码: <strong>{{ currentCheckin.checkin_code }}</strong></span>
          <span v-if="currentCheckin.gesture_pattern">手势: <strong>{{ currentCheckin.gesture_pattern }}</strong></span>
          <span>标题: {{ currentCheckin.title || '无' }}</span>
          <span>允许补签: {{ currentCheckin.allow_makeup === 1 ? '是' : '否' }}</span>
        </div>
        <div class="records-summary">
          总人数: <strong>{{ checkinRecords.length }}</strong> 人 |
          出勤: <strong style="color: #67C23A;">{{ getPresentCount() }}</strong> 人 |
          迟到: <strong style="color: #E6A23C;">{{ getLateCount() }}</strong> 人 |
          早退: <strong style="color: #F56C6C;">{{ getEarlyLeaveCount() }}</strong> 人 |
          旷课: <strong style="color: #909399;">{{ getAbsentCount() }}</strong> 人
        </div>
        <el-table :data="checkinRecords" v-loading="recordsLoading" border size="small" v-if="checkinRecords.length > 0">
          <el-table-column prop="no" label="学号" width="120"></el-table-column>
          <el-table-column prop="student_name" label="姓名" width="120"></el-table-column>
          <el-table-column label="照片" width="100" v-if="currentCheckin.checkin_type === 'photo'">
            <template slot-scope="scope">
              <img v-if="scope.row.photo_url" :src="$httpUrl + scope.row.photo_url" style="width:60px;height:60px;object-fit:cover;" />
              <span v-else style="color:#ccc;">无</span>
            </template>
          </el-table-column>
          <el-table-column prop="checkin_time" label="签到时间" width="180"></el-table-column>
          <el-table-column label="签到状态" width="120">
            <template slot-scope="scope">
              <el-tag v-if="scope.row.status === 'present'" type="success" size="small">出勤</el-tag>
              <el-tag v-else-if="scope.row.status === 'late'" type="warning" size="small">迟到</el-tag>
              <el-tag v-else-if="scope.row.status === 'early_leave'" type="warning" size="small">早退</el-tag>
              <el-tag v-else-if="scope.row.status === 'absent'" type="danger" size="small">旷课</el-tag>
              <el-tag v-else type="info" size="small">未签到</el-tag>
            </template>
          </el-table-column>
          <el-table-column label="操作" width="200">
            <template slot-scope="scope">
              <el-button v-if="!scope.row.status" type="text" size="small" @click="teacherSign(scope.row)">代签</el-button>
              <el-dropdown v-else @command="(cmd) => updateStatus(scope.row, cmd)" size="small">
                <el-button type="text" size="small">修改状态<i class="el-icon-arrow-down el-icon--right"></i></el-button>
                <el-dropdown-menu slot="dropdown">
                  <el-dropdown-item command="present">出勤</el-dropdown-item>
                  <el-dropdown-item command="late">迟到</el-dropdown-item>
                  <el-dropdown-item command="early_leave">早退</el-dropdown-item>
                  <el-dropdown-item command="absent">旷课</el-dropdown-item>
                </el-dropdown-menu>
              </el-dropdown>
            </template>
          </el-table-column>
        </el-table>
        <el-empty v-else description="暂无签到记录"></el-empty>
      </div>
      <div slot="footer">
        <el-button @click="recordsDialogVisible = false">关闭</el-button>
      </div>
    </el-dialog>

    <!-- 二维码展示弹窗 -->
    <el-dialog title="二维码签到" :visible.sync="qrcodeDialogVisible" width="400px">
      <div style="text-align: center;">
        <div ref="qrcodeContainer" style="display: inline-block;"></div>
        <p style="color: #909399; margin-top: 12px;">请学生扫描二维码完成签到</p>
      </div>
      <div slot="footer">
        <el-button @click="qrcodeDialogVisible = false">关闭</el-button>
      </div>
    </el-dialog>

    <!-- 手势图案展示弹窗 -->
    <el-dialog title="手势图案" :visible.sync="gestureDisplayVisible" width="350px">
      <div style="text-align: center;">
        <svg width="200" height="200">
          <line v-for="(line, i) in gestureDisplayLines" :key="'gl'+i"
            :x1="line.x1" :y1="line.y1" :x2="line.x2" :y2="line.y2"
            stroke="#409EFF" stroke-width="4" stroke-linecap="round"/>
          <circle v-for="(dot, i) in gestureDisplayDots" :key="'gd'+i"
            :cx="dot.cx" :cy="dot.cy" r="16"
            :fill="dot.active ? '#409EFF' : '#E4E7ED'"
            :stroke="dot.active ? '#337ECC' : '#C0C4CC'" stroke-width="2"/>
          <text v-for="(dot, i) in gestureDisplayDots" :key="'gt'+i"
            :x="dot.cx" :y="dot.cy + 5" text-anchor="middle" font-size="12"
            :fill="dot.active ? '#fff' : '#909399'">{{ i + 1 }}</text>
        </svg>
        <p style="color: #909399; margin-top: 8px;">手势序列: {{ gestureDisplayPattern }}</p>
      </div>
      <div slot="footer">
        <el-button @click="gestureDisplayVisible = false">关闭</el-button>
      </div>
    </el-dialog>

    <!-- 作业发布弹窗 -->
    <el-dialog title="发布作业" :visible.sync="homeworkDialogVisible" width="500px" @close="homeworkDialogVisible = false">
      <el-form label-width="90px">
        <el-form-item label="作业标题" required>
          <el-input v-model="homeworkForm.title" placeholder="请输入作业标题"></el-input>
        </el-form-item>
        <el-form-item label="作业内容">
          <el-input type="textarea" v-model="homeworkForm.content" placeholder="请输入作业内容/要求" :rows="4"></el-input>
        </el-form-item>
        <el-form-item label="截止时间">
          <el-date-picker v-model="homeworkForm.deadline" type="datetime" placeholder="选择截止时间" value-format="yyyy-MM-dd HH:mm:ss" style="width: 100%;"></el-date-picker>
        </el-form-item>
        <el-form-item label="附件">
          <el-upload
            :action="$httpUrl + '/api/upload'"
            :on-success="handleHomeworkFileUpload"
            :on-remove="handleHomeworkFileRemove"
            :file-list="homeworkFileList"
            :limit="1"
            list-type="text">
            <el-button size="small" type="primary">上传附件</el-button>
            <span style="margin-left: 10px; color: #909399; font-size: 12px;">可选</span>
          </el-upload>
        </el-form-item>
        <el-form-item label="允许补交">
          <el-switch v-model="homeworkForm.allowLateSubmission"></el-switch>
        </el-form-item>
      </el-form>
      <div slot="footer">
        <el-button @click="homeworkDialogVisible = false">取消</el-button>
        <el-button type="primary" @click="submitHomework">发布</el-button>
      </div>
    </el-dialog>

    <!-- 提交列表弹窗 -->
    <el-dialog :title="'提交列表 - ' + (currentHomeworkForSubmissions ? currentHomeworkForSubmissions.title : '')" :visible.sync="submissionsDialogVisible" width="800px">
      <el-table :data="submissionsList" border size="small" max-height="400">
        <el-table-column prop="no" label="学号" width="120"></el-table-column>
        <el-table-column prop="name" label="姓名" width="100"></el-table-column>
        <el-table-column label="提交状态" width="100">
          <template slot-scope="scope">
            <el-tag v-if="scope.row.submission_status === 'graded'" type="success" size="small">已评分</el-tag>
            <el-tag v-else-if="scope.row.submission_status === 'returned'" type="warning" size="small">已打回</el-tag>
            <el-tag v-else-if="scope.row.submission_status === 'submitted'" type="primary" size="small">已提交</el-tag>
            <el-tag v-else type="info" size="small">未提交</el-tag>
          </template>
        </el-table-column>
        <el-table-column label="提交内容" show-overflow-tooltip>
          <template slot-scope="scope">{{ scope.row.submission_content || '-' }}</template>
        </el-table-column>
        <el-table-column label="分数" width="80">
          <template slot-scope="scope">{{ scope.row.score != null ? scope.row.score : '-' }}</template>
        </el-table-column>
        <el-table-column label="操作" width="150">
          <template slot-scope="scope">
            <template v-if="scope.row.submission_status">
              <el-button v-if="scope.row.submission_status === 'submitted' || scope.row.submission_status === 'returned'" type="text" size="small" @click="openGradingDialog(scope.row)">评分</el-button>
              <el-button v-if="scope.row.submission_status === 'submitted' || scope.row.submission_status === 'graded'" type="text" size="small" style="color: #E6A23C;" @click="doReturn(scope.row)">打回</el-button>
            </template>
            <span v-else style="color: #ccc;">-</span>
          </template>
        </el-table-column>
      </el-table>
    </el-dialog>

    <!-- 评分弹窗 -->
    <el-dialog title="评分与评语" :visible.sync="gradingDialogVisible" width="450px">
      <el-form label-width="80px">
        <el-form-item label="分数">
          <el-input-number v-model="gradeForm.score" :min="0" :max="100" :precision="1" placeholder="请输入分数"></el-input-number>
        </el-form-item>
        <el-form-item label="评语">
          <el-input type="textarea" v-model="gradeForm.comment" placeholder="请输入评语" :rows="3"></el-input>
        </el-form-item>
      </el-form>
      <div slot="footer">
        <el-button @click="gradingDialogVisible = false">取消</el-button>
        <el-button type="primary" @click="doGrade">保存</el-button>
      </div>
    </el-dialog>

    <!-- 考试结果弹窗 -->
    <el-dialog :title="'考试成绩 - ' + (currentExamForSubmissions ? currentExamForSubmissions.title : '')" :visible.sync="examSubmissionsDialogVisible" width="800px">
      <el-table :data="examSubmissionsList" border size="small" max-height="400">
        <el-table-column prop="no" label="学号" width="120"></el-table-column>
        <el-table-column prop="name" label="姓名" width="100"></el-table-column>
        <el-table-column label="成绩状态" width="100">
          <template slot-scope="scope">
            <el-tag v-if="scope.row.submission_status === 'graded'" type="success" size="small">已评分</el-tag>
            <el-tag v-else type="info" size="small">未评分</el-tag>
          </template>
        </el-table-column>
        <el-table-column label="分数" width="80">
          <template slot-scope="scope">{{ scope.row.score != null ? scope.row.score : '-' }}</template>
        </el-table-column>
        <el-table-column label="评语" show-overflow-tooltip>
          <template slot-scope="scope">{{ scope.row.comment || '-' }}</template>
        </el-table-column>
        <el-table-column label="评分时间" width="180">
          <template slot-scope="scope">{{ scope.row.submitted_at || '-' }}</template>
        </el-table-column>
        <el-table-column label="操作" width="80">
          <template slot-scope="scope">
            <el-button type="text" size="small" @click="openExamGradingDialog(scope.row)">评分</el-button>
          </template>
        </el-table-column>
      </el-table>
    </el-dialog>

    <!-- 考试评分弹窗 -->
    <el-dialog title="考试成绩评分" :visible.sync="examGradingDialogVisible" width="450px">
      <el-form label-width="80px">
        <el-form-item label="分数">
          <el-input-number v-model="examGradeForm.score" :min="0" :max="100" :precision="1" placeholder="请输入分数"></el-input-number>
        </el-form-item>
        <el-form-item label="评语">
          <el-input type="textarea" v-model="examGradeForm.comment" placeholder="请输入评语" :rows="3"></el-input>
        </el-form-item>
      </el-form>
      <div slot="footer">
        <el-button @click="examGradingDialogVisible = false">取消</el-button>
        <el-button type="primary" @click="doExamGrade">保存</el-button>
      </div>
    </el-dialog>

    <!-- 讨论详情弹窗 -->
    <el-dialog :title="'讨论详情 - ' + (currentDiscussionDetail ? currentDiscussionDetail.title : '')" :visible.sync="discussionDetailDialogVisible" width="800px">
      <div v-if="currentDiscussionDetail">
        <div class="records-info">
          <span>发布人: {{ discussionDetailPublisher || '-' }}</span>
          <span>发布时间: {{ currentDiscussionDetail.created_at || '-' }}</span>
          <span>状态: {{ currentDiscussionDetail.status === 'closed' ? '已关闭' : '进行中' }}</span>
        </div>
        <div class="records-summary" style="margin-bottom: 12px;">
          讨论内容: {{ currentDiscussionDetail.content || '无' }}
        </div>
        <div class="records-summary">
          总人数: <strong>{{ discussionStudents.length }}</strong> 人
        </div>
        <el-table :data="discussionStudents" border size="small" max-height="400" v-if="discussionStudents.length > 0">
          <el-table-column prop="no" label="学号" width="120"></el-table-column>
          <el-table-column prop="name" label="姓名" width="100"></el-table-column>
          <el-table-column label="参与状态" width="120">
            <template slot-scope="">
              <el-tag type="info" size="small">待参与</el-tag>
            </template>
          </el-table-column>
        </el-table>
        <el-empty v-else description="暂无学生"></el-empty>
      </div>
      <div slot="footer">
        <el-button @click="discussionDetailDialogVisible = false">关闭</el-button>
      </div>
    </el-dialog>

    <!-- 考试发布弹窗 -->
    <el-dialog title="发布考试" :visible.sync="examDialogVisible" width="500px" @close="examDialogVisible = false">
      <el-form label-width="90px">
        <el-form-item label="考试标题" required>
          <el-input v-model="examForm.title" placeholder="请输入考试标题"></el-input>
        </el-form-item>
        <el-form-item label="考试说明">
          <el-input type="textarea" v-model="examForm.content" placeholder="请输入考试说明" :rows="4"></el-input>
        </el-form-item>
        <el-form-item label="考试时间">
          <el-date-picker v-model="examForm.examDate" type="datetime" placeholder="选择考试时间" value-format="yyyy-MM-dd HH:mm:ss" style="width: 100%;"></el-date-picker>
        </el-form-item>
        <el-form-item label="考试时长">
          <el-input-number v-model="examForm.duration" :min="1" :max="999" placeholder="分钟" style="width: 100%;"></el-input-number>
        </el-form-item>
      </el-form>
      <div slot="footer">
        <el-button @click="examDialogVisible = false">取消</el-button>
        <el-button type="primary" @click="submitExam">发布</el-button>
      </div>
    </el-dialog>

    <!-- 讨论发布弹窗 -->
    <el-dialog title="发布讨论" :visible.sync="discussionDialogVisible" width="500px" @close="discussionDialogVisible = false">
      <el-form label-width="90px">
        <el-form-item label="讨论标题" required>
          <el-input v-model="discussionForm.title" placeholder="请输入讨论标题"></el-input>
        </el-form-item>
        <el-form-item label="讨论内容">
          <el-input type="textarea" v-model="discussionForm.content" placeholder="请输入讨论内容" :rows="4"></el-input>
        </el-form-item>
      </el-form>
      <div slot="footer">
        <el-button @click="discussionDialogVisible = false">取消</el-button>
        <el-button type="primary" @click="submitDiscussion">发布</el-button>
      </div>
    </el-dialog>

    <!-- 学生管理弹窗 -->
    <el-dialog title="学生管理" :visible.sync="studentDialogVisible" width="700px" @close="closeStudentDialog">
      <div style="margin-bottom: 10px; font-size: 14px; color: #606266;">
        课程：<strong>{{ courseInfo.courseName }}</strong>
      </div>

      <div style="margin: 15px 0; display: flex; gap: 10px;">
        <el-input v-model="studentSearchKeyword" placeholder="输入学号或姓名搜索学生"
                  style="width: 250px;" @keyup.enter.native="searchStudents" clearable></el-input>
        <el-button type="primary" @click="searchStudents" :loading="studentSearchLoading">搜索</el-button>
      </div>

      <div v-if="studentSearchResults.length > 0" style="margin-bottom: 15px;">
        <h4>搜索结果</h4>
        <el-table :data="studentSearchResults" border size="small" max-height="200">
          <el-table-column prop="no" label="学号" width="120"></el-table-column>
          <el-table-column prop="name" label="姓名" width="120"></el-table-column>
          <el-table-column label="操作" width="80">
            <template slot-scope="scope">
              <el-button type="text" size="small" @click="addStudentToCourse(scope.row)">添加</el-button>
            </template>
          </el-table-column>
        </el-table>
      </div>
      <div v-else-if="studentSearchKeyword && !studentSearchLoading" style="color: #999; margin-bottom: 15px;">
        未搜索到匹配的学生
      </div>

      <h4>已添加学生 ({{ enrolledStudents.length }})</h4>
      <el-table :data="enrolledStudents" border size="small" max-height="300" v-loading="enrolledLoading">
        <el-table-column prop="no" label="学号" width="120"></el-table-column>
        <el-table-column prop="studentName" label="姓名" width="120"></el-table-column>
        <el-table-column prop="addTime" label="添加时间" width="180"></el-table-column>
        <el-table-column label="操作" width="80">
          <template slot-scope="scope">
            <el-button type="text" size="small" style="color: #f56c6c;" @click="removeStudentFromCourse(scope.row)">移除</el-button>
          </template>
        </el-table-column>
      </el-table>

      <div slot="footer">
        <el-button @click="studentDialogVisible = false">关闭</el-button>
      </div>
    </el-dialog>
  </div>
</template>

<script>
export default {
  name: 'TeacherCourseDetailPage',
  data() {
    return {
      activeTab: 'task',
      courseId: null,
      currentUser: null,
      courseInfo: {},
      weekDays: [
        { value: 1, label: '周一' },
        { value: 2, label: '周二' },
        { value: 3, label: '周三' },
        { value: 4, label: '周四' },
        { value: 5, label: '周五' },
        { value: 6, label: '周六' },
        { value: 7, label: '周日' }
      ],
      // 学生管理
      studentDialogVisible: false,
      studentSearchKeyword: '',
      studentSearchResults: [],
      studentSearchLoading: false,
      enrolledStudents: [],
      enrolledLoading: false,
      // 签到相关
      checkinDialogVisible: false,
      checkinForm: { checkinType: 'qrcode', title: '', gesturePattern: '', durationMinutes: 0, allowMakeup: 0 },
      checkinList: [],
      checkinLoading: false,
      checkinTypeLabel: { qrcode: '二维码签到', photo: '拍照签到', gesture: '手势签到', code: '四位数签到码签到' },
      // 签到结果
      recordsDialogVisible: false,
      currentCheckin: null,
      checkinRecords: [],
      recordsLoading: false,
      // 二维码
      qrcodeDialogVisible: false,
      // 手势展示
      gestureDisplayVisible: false,
      gestureDisplayPattern: '',
      gestureDisplayDots: [],
      gestureDisplayLines: [],
      // 手势
      gestureDots: [],
      gestureLines: [],
      gesturePoints: [],
      isDrawing: false,
      // 作业相关
      homeworkDialogVisible: false,
      homeworkForm: { title: '', content: '', deadline: '', allowLateSubmission: false },
      homeworkFileList: [],
      homeworkFileUrl: '',
      homeworkList: [],
      homeworkLoading: false,
      submissionsDialogVisible: false,
      submissionsList: [],
      currentHomeworkForSubmissions: null,
      gradingDialogVisible: false,
      gradeForm: { submissionId: null, score: '', comment: '' },
      // 考试相关
      examDialogVisible: false,
      examForm: { title: '', content: '', examDate: '', duration: '' },
      examList: [],
      examLoading: false,
      // 讨论相关
      discussionDialogVisible: false,
      discussionForm: { title: '', content: '' },
      discussionList: [],
      discussionLoading: false,
      discussionDetailDialogVisible: false,
      currentDiscussionDetail: null,
      discussionStudents: [],
      discussionDetailPublisher: '',
      // 考试结果相关
      examSubmissionsDialogVisible: false,
      currentExamForSubmissions: null,
      examSubmissionsList: [],
      examGradingDialogVisible: false,
      examGradeForm: { examId: null, studentId: null, score: '', comment: '' },
      // 懒加载标记
      loadedTabs: {}
    }
  },
  computed: {
    weekLabel() {
      if (this.courseInfo && this.courseInfo.weekday) {
        const day = this.weekDays.find(d => d.value === this.courseInfo.weekday)
        return day ? day.label : ''
      }
      return ''
    },
    scheduleTypeLabel() {
      const map = { centralized: '集中排课', reservation: '预约', teachingApply: '授课申请' }
      return map[this.courseInfo.scheduleType] || this.courseInfo.scheduleType || '-'
    },
    statusLabel() {
      const map = { centralized: '已排课', 'approved-reservation': '已通过', 'pending-reservation': '待审批', 'approved-teaching': '已通过', 'pending-teaching': '待审批', cancelled: '已取消' }
      return map[this.courseInfo.status] || this.courseInfo.status || '-'
    }
  },
  mounted() {
    this.courseId = this.$route.params.id
    this.courseType = this.$route.params.type || 'schedule'
    this.loadCurrentUser()
    this.loadCourseInfo().then(() => {
      this.loadCheckinList()
    })
    this.initGestureDots()
  },
  methods: {
    loadCurrentUser() {
      const userStr = sessionStorage.getItem('CurUser')
      if (userStr) {
        try { this.currentUser = JSON.parse(userStr) } catch (e) { console.error('解析用户信息失败', e) }
      }
    },
    loadCourseInfo() {
      return new Promise((resolve) => {
        if (!this.courseId) { resolve(); return }
        this.$axios.get(this.$httpUrl + '/schedule/courseDetail', {
          params: { type: this.courseType, scheduleId: this.courseId }
        }).then(res => {
          if (res.data && res.data.code === 0 && res.data.data) {
            this.courseInfo = res.data.data
            console.log('[TeacherCourseDetail] 课程信息:', {
              id: this.courseInfo.id, name: this.courseInfo.courseName,
              scheduleType: this.courseInfo.scheduleType, type: this.courseInfo.type
            })
          } else {
            console.warn('[TeacherCourseDetail] 未找到课程 type=', this.courseType, 'id=', this.courseId)
          }
          resolve()
        }).catch(err => {
          console.error('[TeacherCourseDetail] loadCourseInfo失败:', err)
          resolve()
        })
      })
    },
    goBack() { this.$router.back() },

    // ==================== Tab 切换懒加载 ====================
    onTabClick(tab) {
      const name = tab.name
      if (this.loadedTabs[name]) return
      this.loadedTabs[name] = true
      switch (name) {
        case 'homework': this.loadHomeworkList(); break
        case 'exam': this.loadExamList(); break
        case 'discussion': this.loadDiscussionList(); break
      }
    },

    // ==================== 手势组件 ====================
    initGestureDots() {
      const pos = [55, 100, 145]
      this.gestureDots = []
      for (let r = 0; r < 3; r++) {
        for (let c = 0; c < 3; c++) {
          this.gestureDots.push({ cx: pos[c], cy: pos[r], active: false })
        }
      }
    },
    startGesture(e) {
      this.isDrawing = true
      this.gesturePoints = []
      this.gestureLines = []
      this.gestureDots.forEach(d => d.active = false)
      this.addGesturePoint(e)
    },
    moveGesture(e) {
      if (!this.isDrawing) return
      this.addGesturePoint(e)
    },
    addGesturePoint(e) {
      const svg = e.currentTarget
      const rect = svg.getBoundingClientRect()
      const mx = e.clientX - rect.left
      const my = e.clientY - rect.top
      for (let i = 0; i < this.gestureDots.length; i++) {
        const d = this.gestureDots[i]
        const dist = Math.sqrt((mx - d.cx) ** 2 + (my - d.cy) ** 2)
        if (dist < 24 && !d.active) {
          d.active = true
          this.gesturePoints.push(i + 1)
          if (this.gesturePoints.length > 1) {
            const prev = this.gesturePoints[this.gesturePoints.length - 2] - 1
            this.gestureLines.push({
              x1: this.gestureDots[prev].cx, y1: this.gestureDots[prev].cy,
              x2: d.cx, y2: d.cy
            })
          }
          break
        }
      }
    },
    endGesture() {
      if (!this.isDrawing) return
      this.isDrawing = false
      this.checkinForm.gesturePattern = this.gesturePoints.join('')
    },
    resetGesture() {
      this.checkinForm.gesturePattern = ''
      this.gesturePoints = []
      this.gestureLines = []
      this.gestureDots.forEach(d => d.active = false)
    },
    cancelGestureDraw() {
      this.checkinForm.gesturePattern = ''
      this.gesturePoints = []
      this.gestureLines = []
      this.gestureDots.forEach(d => d.active = false)
      this.isDrawing = false
    },
    onCheckinTypeChange() {
      if (this.checkinForm.checkinType !== 'gesture') {
        this.cancelGestureDraw()
      }
    },

    // ==================== 签到发布 ====================
    openCheckinDialog() {
      this.checkinForm = { checkinType: 'qrcode', title: '', gesturePattern: '', durationMinutes: 0, allowMakeup: 0 }
      this.resetGesture()
      this.checkinDialogVisible = true
    },
    submitCheckin() {
      if (!this.checkinForm.title.trim()) {
        this.$message.warning('请输入签到标题')
        return
      }
      const payload = {
        scheduleId: this.courseId,
        scheduleType: this.courseInfo?.scheduleType || this.courseInfo?.type || 'centralized',
        teacherId: this.currentUser.id,
        checkinType: this.checkinForm.checkinType,
        title: this.checkinForm.title,
        allowMakeup: this.checkinForm.allowMakeup
      }
      if (this.checkinForm.durationMinutes > 0) {
        payload.durationMinutes = this.checkinForm.durationMinutes
      }
      if (this.checkinForm.checkinType === 'gesture') {
        payload.gesturePattern = this.checkinForm.gesturePattern
      }
      this.$axios.post(this.$httpUrl + '/courseActivity/checkin/create', payload).then(res => {
        if (res.data && res.data.code === 0) {
          if (res.data.checkinCode) {
            this.$message.success('签到发布成功，签到码：' + res.data.checkinCode)
          } else {
            this.$message.success('签到发布成功')
          }
          this.checkinDialogVisible = false
          this.cancelGestureDraw()
          this.loadCheckinList()
        } else {
          this.$message.warning(res.data.msg || '发布失败')
        }
      }).catch(() => { this.$message.error('发布失败') })
    },
    loadCheckinList() {
      this.checkinLoading = true
      const params = { scheduleId: this.courseId, scheduleType: this.courseInfo?.scheduleType || this.courseInfo?.type || 'centralized' }
      console.log('[TeacherDetail] loadCheckinList params:', params)
      this.$axios.get(this.$httpUrl + '/courseActivity/checkin/list', { params }).then(res => {
        let list = []
        if (res.data && res.data.code === 0) { list = res.data.data || [] }
        else if (Array.isArray(res.data)) { list = res.data }
        console.log('[TeacherDetail] checkinList响应:', list.length, '条')
        this.checkinList = list
      }).catch(err => { console.error('[TeacherDetail] checkinList失败:', err); this.checkinList = [] }).finally(() => { this.checkinLoading = false })
    },
    getRemainingTime(endTime) {
      if (!endTime) return '不限时'
      const now = new Date()
      const end = new Date(endTime)
      const diff = Math.floor((end - now) / 1000 / 60)
      if (diff <= 0) return '已结束'
      if (diff < 60) return diff + '分钟后结束'
      const hours = Math.floor(diff / 60)
      const mins = diff % 60
      return hours + '小时' + (mins > 0 ? mins + '分钟' : '') + '后结束'
    },

    // ==================== 手势展示 ====================
    showGesturePattern(row) {
      this.gestureDisplayPattern = row.gesture_pattern || ''
      this.gestureDisplayDots = []
      this.gestureDisplayLines = []
      const pos = [55, 100, 145]
      for (let r = 0; r < 3; r++) {
        for (let c = 0; c < 3; c++) {
          const idx = r * 3 + c + 1
          const active = this.gestureDisplayPattern.includes(String(idx))
          this.gestureDisplayDots.push({ cx: pos[c], cy: pos[r], active })
        }
      }
      const nums = this.gestureDisplayPattern.split('').map(Number)
      for (let i = 1; i < nums.length; i++) {
        const prev = nums[i - 1] - 1
        const curr = nums[i] - 1
        this.gestureDisplayLines.push({
          x1: this.gestureDisplayDots[prev].cx, y1: this.gestureDisplayDots[prev].cy,
          x2: this.gestureDisplayDots[curr].cx, y2: this.gestureDisplayDots[curr].cy
        })
      }
      this.gestureDisplayVisible = true
    },

    // ==================== 签到结果 ====================
    showCheckinRecords(checkin) {
      this.currentCheckin = checkin
      this.recordsDialogVisible = true
      this.checkinRecords = []
      this.recordsLoading = true
      this.$axios.get(this.$httpUrl + '/courseActivity/checkin/records', { params: { checkinId: checkin.id } }).then(res => {
        this.checkinRecords = (res.data && res.data.code === 0) ? (res.data.data || []) : []
      }).catch(() => { this.checkinRecords = [] }).finally(() => { this.recordsLoading = false })
    },
    // 统计方法
    getPresentCount() {
      return this.checkinRecords.filter(r => r.status === 'present').length
    },
    getLateCount() {
      return this.checkinRecords.filter(r => r.status === 'late').length
    },
    getEarlyLeaveCount() {
      return this.checkinRecords.filter(r => r.status === 'early_leave').length
    },
    getAbsentCount() {
      return this.checkinRecords.filter(r => r.status === 'absent').length
    },
    // 教师代签
    teacherSign(student) {
      this.$axios.post(this.$httpUrl + '/courseActivity/checkin/teacherSign', {
        checkinId: this.currentCheckin.id,
        studentId: student.student_id
      }).then(res => {
        if (res.data && res.data.code === 0) {
          this.$message.success('代签成功')
          this.showCheckinRecords(this.currentCheckin) // 刷新列表
        } else {
          this.$message.warning(res.data.msg || '代签失败')
        }
      }).catch(() => { this.$message.error('代签失败') })
    },
    // 修改签到状态
    updateStatus(student, newStatus) {
      this.$axios.post(this.$httpUrl + '/courseActivity/checkin/updateStatus', {
        checkinId: this.currentCheckin.id,
        studentId: student.student_id,
        status: newStatus
      }).then(res => {
        if (res.data && res.data.code === 0) {
          this.$message.success('状态修改成功')
          this.showCheckinRecords(this.currentCheckin) // 刷新列表
        } else {
          this.$message.warning(res.data.msg || '修改失败')
        }
      }).catch(() => { this.$message.error('修改失败') })
    },

    // ==================== 关闭签到 ====================
    closeCheckin(checkin) {
      this.$confirm('确定要关闭签到 "' + (checkin.title || '无标题') + '" 吗？', '确认关闭', { confirmButtonText: '确定', cancelButtonText: '取消', type: 'warning' }).then(() => {
        this.$axios.post(this.$httpUrl + '/courseActivity/checkin/close', { checkinId: checkin.id }).then(res => {
          if (res.data && res.data.code === 0) {
            this.$message.success('签到已关闭')
            this.loadCheckinList()
          } else {
            this.$message.warning(res.data.msg || '关闭失败')
          }
        }).catch(() => { this.$message.error('关闭失败') })
      }).catch(() => {})
    },

    // ==================== 二维码展示 ====================
    showQrcodeDialog(checkin) {
      this.qrcodeDialogVisible = true
      this.$nextTick(() => {
        const container = this.$refs.qrcodeContainer
        if (!container) return
        container.innerHTML = ''
        if (window.QRCode) {
          new window.QRCode(container, {
            text: String(checkin.id),
            width: 250,
            height: 250,
            colorDark: '#000000',
            colorLight: '#ffffff'
          })
        } else {
          container.innerHTML = '<p style="color:#f56c6c;">二维码库加载失败，请刷新页面重试</p>'
        }
      })
    },

    // ==================== 作业 ====================
    openHomeworkDialog() { this.homeworkForm = { title: '', content: '', deadline: '', allowLateSubmission: false }; this.homeworkFileList = []; this.homeworkFileUrl = ''; this.homeworkDialogVisible = true },
    handleHomeworkFileUpload(response) {
      if (response.code === 0) { this.homeworkFileUrl = response.data.url; this.$message.success('附件上传成功') }
      else { this.$message.error('上传失败') }
    },
    handleHomeworkFileRemove() { this.homeworkFileUrl = '' },
    submitHomework() {
      if (!this.homeworkForm.title.trim()) { this.$message.warning('请输入作业标题'); return }
      this.$axios.post(this.$httpUrl + '/courseActivity/homework/create', {
        scheduleId: this.courseId, scheduleType: this.courseInfo?.scheduleType || this.courseInfo?.type || 'centralized', teacherId: this.currentUser.id,
        title: this.homeworkForm.title, content: this.homeworkForm.content,
        deadline: this.homeworkForm.deadline || null,
        fileUrl: this.homeworkFileUrl || null,
        allowLateSubmission: this.homeworkForm.allowLateSubmission
      }).then(res => {
        if (res.data && res.data.code === 0) { this.$message.success('作业发布成功'); this.homeworkDialogVisible = false; this.homeworkFileList = []; this.homeworkFileUrl = ''; this.loadHomeworkList() }
        else { this.$message.warning(res.data.msg || '发布失败') }
      }).catch(() => { this.$message.error('发布失败') })
    },
    deleteHomework(row) {
      this.$confirm('确定删除作业「' + row.title + '」吗？', '提示', { type: 'warning' }).then(() => {
        this.$axios.post(this.$httpUrl + '/courseActivity/homework/delete', { id: row.id }).then(res => {
          if (res.data && res.data.code === 0) { this.$message.success('删除成功'); this.loadHomeworkList() }
          else { this.$message.warning(res.data.msg || '删除失败') }
        }).catch(() => { this.$message.error('删除失败') })
      }).catch(() => {})
    },
    loadHomeworkList() {
      this.homeworkLoading = true
      const params = { scheduleId: this.courseId, scheduleType: this.courseInfo?.scheduleType || this.courseInfo?.type || 'centralized' }
      console.log('[TeacherDetail] loadHomeworkList params:', params)
      this.$axios.get(this.$httpUrl + '/courseActivity/homework/list', { params }).then(res => {
        let list = []
        if (res.data && res.data.code === 0) { list = res.data.data || [] }
        else if (Array.isArray(res.data)) { list = res.data }
        console.log('[TeacherDetail] homeworkList响应:', list.length, '条')
        this.homeworkList = list
      }).catch(err => { console.error('[TeacherDetail] homeworkList失败:', err); this.homeworkList = [] }).finally(() => { this.homeworkLoading = false })
    },
    openHomeworkSubmissions(homework) {
      this.currentHomeworkForSubmissions = homework
      this.submissionsList = []
      this.submissionsDialogVisible = true
      this.$axios.get(this.$httpUrl + '/courseActivity/homework/submissions', { params: { homeworkId: homework.id } }).then(res => {
        this.submissionsList = (res.data && res.data.code === 0) ? (res.data.data || []) : []
      }).catch(() => { this.submissionsList = [] })
    },
    openGradingDialog(submission) {
      this.gradeForm = {
        submissionId: submission.submission_id,
        score: submission.score != null ? submission.score : '',
        comment: submission.comment || ''
      }
      this.gradingDialogVisible = true
    },
    doGrade() {
      this.$axios.post(this.$httpUrl + '/courseActivity/homework/grade', {
        submissionId: this.gradeForm.submissionId,
        score: this.gradeForm.score !== '' ? parseFloat(this.gradeForm.score) : null,
        comment: this.gradeForm.comment || null
      }).then(res => {
        if (res.data && res.data.code === 0) {
          this.$message.success('评分成功')
          this.gradingDialogVisible = false
          this.openHomeworkSubmissions(this.currentHomeworkForSubmissions)
        } else { this.$message.warning(res.data.msg || '评分失败') }
      }).catch(() => { this.$message.error('评分失败') })
    },
    doReturn(submission) {
      this.$prompt('请输入打回原因', '打回作业', { inputType: 'textarea', inputPlaceholder: '可选' }).then(({ value }) => {
        this.$axios.post(this.$httpUrl + '/courseActivity/homework/return', {
          submissionId: submission.submission_id,
          comment: value || null
        }).then(res => {
          if (res.data && res.data.code === 0) {
            this.$message.success('已打回')
            this.openHomeworkSubmissions(this.currentHomeworkForSubmissions)
          } else { this.$message.warning(res.data.msg || '打回失败') }
        }).catch(() => { this.$message.error('打回失败') })
      }).catch(() => {})
    },

    // ==================== 考试 ====================
    openExamDialog() { this.examForm = { title: '', content: '', examDate: '', duration: '' }; this.examDialogVisible = true },
    submitExam() {
      if (!this.examForm.title.trim()) { this.$message.warning('请输入考试标题'); return }
      this.$axios.post(this.$httpUrl + '/courseActivity/exam/create', {
        scheduleId: this.courseId, scheduleType: this.courseInfo?.scheduleType || this.courseInfo?.type || 'centralized', teacherId: this.currentUser.id,
        title: this.examForm.title, content: this.examForm.content, examDate: this.examForm.examDate || null, duration: this.examForm.duration || null
      }).then(res => {
        if (res.data && res.data.code === 0) { this.$message.success('考试发布成功'); this.examDialogVisible = false; this.loadExamList() }
        else { this.$message.warning(res.data.msg || '发布失败') }
      }).catch(() => { this.$message.error('发布失败') })
    },
    loadExamList() {
      this.examLoading = true
      const params = { scheduleId: this.courseId, scheduleType: this.courseInfo?.scheduleType || this.courseInfo?.type || 'centralized' }
      console.log('[TeacherDetail] loadExamList params:', params)
      this.$axios.get(this.$httpUrl + '/courseActivity/exam/list', { params }).then(res => {
        let list = []
        if (res.data && res.data.code === 0) { list = res.data.data || [] }
        else if (Array.isArray(res.data)) { list = res.data }
        console.log('[TeacherDetail] examList响应:', list.length, '条')
        this.examList = list
      }).catch(err => { console.error('[TeacherDetail] examList失败:', err); this.examList = [] }).finally(() => { this.examLoading = false })
    },

    // ==================== 讨论 ====================
    openDiscussionDialog() { this.discussionForm = { title: '', content: '' }; this.discussionDialogVisible = true },
    submitDiscussion() {
      if (!this.discussionForm.title.trim()) { this.$message.warning('请输入讨论标题'); return }
      this.$axios.post(this.$httpUrl + '/courseActivity/discussion/create', {
        scheduleId: this.courseId, scheduleType: this.courseInfo?.scheduleType || this.courseInfo?.type || 'centralized', teacherId: this.currentUser.id, title: this.discussionForm.title, content: this.discussionForm.content
      }).then(res => {
        if (res.data && res.data.code === 0) { this.$message.success('讨论发布成功'); this.discussionDialogVisible = false; this.loadDiscussionList() }
        else { this.$message.warning(res.data.msg || '发布失败') }
      }).catch(() => { this.$message.error('发布失败') })
    },
    loadDiscussionList() {
      this.discussionLoading = true
      const params = { scheduleId: this.courseId, scheduleType: this.courseInfo?.scheduleType || this.courseInfo?.type || 'centralized' }
      console.log('[TeacherDetail] loadDiscussionList params:', params)
      this.$axios.get(this.$httpUrl + '/courseActivity/discussion/list', { params }).then(res => {
        let list = []
        if (res.data && res.data.code === 0) { list = res.data.data || [] }
        else if (Array.isArray(res.data)) { list = res.data }
        console.log('[TeacherDetail] discussionList响应:', list.length, '条')
        this.discussionList = list
      }).catch(err => { console.error('[TeacherDetail] discussionList失败:', err); this.discussionList = [] }).finally(() => { this.discussionLoading = false })
    },

    // ==================== 讨论详情 ====================
    openDiscussionDetail(discussion) {
      this.currentDiscussionDetail = discussion
      this.discussionStudents = []
      this.discussionDetailPublisher = ''
      this.discussionDetailDialogVisible = true
      this.$axios.get(this.$httpUrl + '/courseActivity/discussion/detail', { params: { discussionId: discussion.id } }).then(res => {
        if (res.data && res.data.code === 0) {
          this.discussionStudents = res.data.students || []
          if (res.data.detail) {
            this.currentDiscussionDetail = res.data.detail
          }
        }
      }).catch(err => { console.error('[TeacherDetail] discussionDetail失败:', err) })
    },

    // ==================== 考试结果 ====================
    openExamSubmissions(exam) {
      this.currentExamForSubmissions = exam
      this.examSubmissionsList = []
      this.examSubmissionsDialogVisible = true
      this.$axios.get(this.$httpUrl + '/courseActivity/exam/submissions', { params: { examId: exam.id } }).then(res => {
        this.examSubmissionsList = (res.data && res.data.code === 0) ? (res.data.data || []) : []
      }).catch(() => { this.examSubmissionsList = [] })
    },
    openExamGradingDialog(submission) {
      this.examGradeForm = {
        examId: this.currentExamForSubmissions ? this.currentExamForSubmissions.id : null,
        studentId: submission.student_id,
        score: submission.score != null ? submission.score : '',
        comment: submission.comment || ''
      }
      this.examGradingDialogVisible = true
    },
    doExamGrade() {
      this.$axios.post(this.$httpUrl + '/courseActivity/exam/grade', {
        examId: this.examGradeForm.examId,
        studentId: this.examGradeForm.studentId,
        score: this.examGradeForm.score !== '' ? parseFloat(this.examGradeForm.score) : null,
        comment: this.examGradeForm.comment || null
      }).then(res => {
        if (res.data && res.data.code === 0) {
          this.$message.success('评分成功')
          this.examGradingDialogVisible = false
          this.openExamSubmissions(this.currentExamForSubmissions)
        } else { this.$message.warning(res.data.msg || '评分失败') }
      }).catch(() => { this.$message.error('评分失败') })
    },

    // ==================== 学生管理 ====================
    openStudentDialog() { this.studentDialogVisible = true; this.studentSearchKeyword = ''; this.studentSearchResults = []; this.loadEnrolledStudents() },
    closeStudentDialog() { this.studentSearchKeyword = ''; this.studentSearchResults = []; this.enrolledStudents = [] },
    searchStudents() {
      if (!this.studentSearchKeyword.trim()) { this.$message.warning('请输入学号或姓名'); return }
      this.studentSearchLoading = true
      this.$axios.get(this.$httpUrl + '/schedule/searchStudent', { params: { keyword: this.studentSearchKeyword.trim() } }).then(res => {
        this.studentSearchLoading = false
        this.studentSearchResults = (res.data && res.data.code === 0) ? (res.data.data || []) : []
      }).catch(() => { this.studentSearchLoading = false; this.studentSearchResults = [] })
    },
    addStudentToCourse(student) {
      this.$axios.post(this.$httpUrl + '/schedule/addStudent', {
        scheduleId: this.courseInfo.id,
        studentId: student.id,
        scheduleType: this.courseInfo?.scheduleType || this.courseInfo?.type || 'centralized'
      }).then(res => {
        if (res.data && res.data.code === 0) { this.$message.success('添加成功'); this.loadEnrolledStudents(); this.studentSearchResults = this.studentSearchResults.filter(s => s.id !== student.id) }
        else { this.$message.warning(res.data.msg || '添加失败') }
      }).catch(() => { this.$message.error('添加失败') })
    },
    loadEnrolledStudents() {
      this.enrolledLoading = true
      const params = { scheduleId: this.courseInfo.id, scheduleType: this.courseInfo?.scheduleType || this.courseInfo?.type || 'centralized' }
      this.$axios.get(this.$httpUrl + '/schedule/students', { params }).then(res => {
        this.enrolledLoading = false
        this.enrolledStudents = (res.data && res.data.code === 0) ? (res.data.data || []) : []
      }).catch(() => { this.enrolledLoading = false; this.enrolledStudents = [] })
    },
    removeStudentFromCourse(student) {
      this.$confirm('确定要将学生 ' + student.studentName + '(' + student.no + ') 从课程中移除吗？', '确认移除', { confirmButtonText: '确定', cancelButtonText: '取消', type: 'warning' }).then(() => {
        this.$axios.post(this.$httpUrl + '/schedule/removeStudent', {
          scheduleId: this.courseInfo.id,
          studentId: student.studentId,
          scheduleType: this.courseInfo?.scheduleType || this.courseInfo?.type || 'centralized'
        }).then(res => {
          if (res.data && res.data.code === 0) { this.$message.success('移除成功'); this.loadEnrolledStudents() }
          else { this.$message.warning(res.data.msg || '移除失败') }
        }).catch(() => { this.$message.error('移除失败') })
      }).catch(() => {})
    }
  }
}
</script>

<style scoped>
.course-detail-page { padding: 24px; }
.detail-header { display: flex; align-items: center; gap: 16px; margin-bottom: 24px; }
.header-title { font-size: 20px; font-weight: 600; color: #303133; }
.detail-tabs .tab-content { padding: 10px 0; }
.tab-toolbar { margin-bottom: 12px; }
.more-section h4 { font-size: 15px; color: #303133; margin-bottom: 12px; }
.info-list { display: flex; flex-direction: column; gap: 8px; }
.info-item { display: flex; align-items: center; font-size: 14px; }
.info-item label { width: 80px; color: #909399; flex-shrink: 0; }
.info-item span { color: #303133; }
.records-info { display: flex; gap: 20px; flex-wrap: wrap; margin-bottom: 12px; color: #606266; font-size: 14px; }
.records-summary { margin-bottom: 12px; font-size: 14px; color: #303133; }
.gesture-grid { display: inline-block; cursor: pointer; user-select: none; border: 1px solid #E4E7ED; border-radius: 8px; padding: 4px; }
</style>